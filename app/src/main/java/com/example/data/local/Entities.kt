package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class AccountStatusType {
    APPROVED,
    PENDING,
    REJECTED,
    INACTIVE
}

@Entity(tableName = "students")
data class StudentAccountEntity(
    @PrimaryKey val mobile: String,
    val serverUserId: Int = 0,
    val studentId: Int = 0,
    val fullName: String,
    val firstName: String,
    val lastName: String,
    val studentCode: String,
    val level: String,
    val status: String // AccountStatusType.name
)
