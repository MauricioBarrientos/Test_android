package com.epayco.countries.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val cca2: String,
    val commonName: String,
    val flagPng: String
)
