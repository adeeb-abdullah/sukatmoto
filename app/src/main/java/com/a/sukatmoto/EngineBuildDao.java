package com.a.sukatmoto;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface EngineBuildDao {
    @Query("SELECT * FROM engine_builds ORDER BY timestamp DESC")
    List<EngineBuild> getAll();

    @Query("SELECT * FROM engine_builds WHERE id = :id")
    EngineBuild getById(int id);

    @Insert
    void insert(EngineBuild build);

    @Update
    void update(EngineBuild build);

    @Delete
    void delete(EngineBuild build);
}
