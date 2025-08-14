package org.zairotech.facerecognition


import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StudentRepository(private val dao: StudentDao) {
    fun observeStudents() = dao.observeAll()
    suspend fun add(student: StudentEntity) = dao.insert(student)
}

class StudentViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.get(app)
    private val repo = StudentRepository(db.studentDao())

    val students: StateFlow<List<StudentEntity>> =
        repo.observeStudents()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun saveStudent(name: String, id: String, imagePath: String) {
        viewModelScope.launch {
            repo.add(StudentEntity(studentName = name, studentId = id, faceImagePath = imagePath))
        }
    }
}
