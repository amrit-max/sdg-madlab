package com.example.sdg.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import com.example.sdg.data.local.entity.UserEntity;

@Dao
public interface UserDao {

    @Query("SELECT * FROM users WHERE userId = :userId")
    UserEntity getUserById(String userId);

    @Query("SELECT * FROM users LIMIT 1")
    UserEntity getFirstUser();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertUser(UserEntity user);

    @Update
    void updateUser(UserEntity user);

    @Query("DELETE FROM users")
    void deleteAllUsers();
}
