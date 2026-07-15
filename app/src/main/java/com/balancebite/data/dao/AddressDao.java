package com.balancebite.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import com.balancebite.data.entity.Address;
import java.util.List;

@Dao
public interface AddressDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Address address);

    @Update
    void update(Address address);

    @Query("SELECT * FROM addresses WHERE userId = :userId")
    LiveData<List<Address>> getAddressesForUser(String userId);
}
