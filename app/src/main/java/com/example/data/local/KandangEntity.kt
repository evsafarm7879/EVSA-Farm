package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "kandang",
    indices = [Index(value = ["nomor"], unique = true)],
)
data class KandangEntity(
    @PrimaryKey val id: Int,
    val nomor: String,
    @ColumnInfo(name = "jumlah_ayam") val jumlahAyam: Int,
    val catatan: String = "",
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis(),
)
