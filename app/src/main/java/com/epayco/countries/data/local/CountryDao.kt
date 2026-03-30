package com.epayco.countries.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CountryDao {
    @Query("SELECT cca2 FROM favorites")
    fun getFavoriteIds(): Flow<List<String>>

    @Query("SELECT * FROM favorites ORDER BY commonName ASC")
    fun getAllFavorites(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE cca2 = :cca2")
    suspend fun deleteFavorite(cca2: String)

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE cca2 = :cca2)")
    suspend fun isFavorite(cca2: String): Boolean
}
