package com.example.plantera.data.timetable

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.plantera.data.bed.Bed

@Entity(tableName = "timetable",
    foreignKeys = [
        ForeignKey(
            entity = Bed::class,
            parentColumns = ["id"],
            childColumns = ["bedId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("bedId")]
)
data class Timetable(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val bedId: Int,
    val name: String,
    val description: String,
    val typeOfWork: String,
    val date: String,
    val time: String,
    val isEveryday: Boolean,
    val isDone: Boolean
)
