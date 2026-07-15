package com.balancebite.data;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.balancebite.data.dao.MealDao;
import com.balancebite.data.dao.SubscriptionDao;
import com.balancebite.data.dao.UserDao;
import com.balancebite.data.dao.WaterLogDao;
import com.balancebite.data.entity.Meal;
import com.balancebite.data.entity.Subscription;
import com.balancebite.data.entity.User;
import com.balancebite.data.entity.WaterLog;

import androidx.room.TypeConverters;
import com.balancebite.data.dao.AddressDao;
import com.balancebite.data.dao.OrderDao;
import com.balancebite.data.dao.ProgressLogDao;
import com.balancebite.data.entity.Address;
import com.balancebite.data.entity.Order;
import com.balancebite.data.entity.ProgressLog;
import com.balancebite.data.entity.Converters;

@Database(entities = {User.class, Meal.class, Subscription.class, Address.class, Order.class, ProgressLog.class, WaterLog.class}, version = 2, exportSchema = false)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {
    private static volatile AppDatabase INSTANCE;

    public abstract UserDao userDao();
    public abstract MealDao mealDao();
    public abstract SubscriptionDao subscriptionDao();
    public abstract AddressDao addressDao();
    public abstract OrderDao orderDao();
    public abstract ProgressLogDao progressLogDao();
    public abstract WaterLogDao waterLogDao();

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "balancebite_database")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
