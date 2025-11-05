package com.amel196post5.postes5amel196

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "barang")
data class Barang(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "nama")
    val Nama: String,

    @ColumnInfo(name = "jenis")
    val Jenis: String,

    @ColumnInfo(name = "harga")
    val Harga: Int
)