package com.nexacity.app.db;
import android.content.Context;
import androidx.room.*;
import com.nexacity.app.db.dao.*;
import com.nexacity.app.db.entity.*;

@Database(entities={UserEntity.class,CategoryEntity.class,ProductEntity.class,
    OrderEntity.class,OrderItemEntity.class,RestaurantEntity.class,TaxiRideEntity.class,
    RentalEntity.class,EventEntity.class,TicketEntity.class,CourseEntity.class,
    UserCourseEntity.class,PostEntity.class,CommentEntity.class,ReviewEntity.class,
    MessageEntity.class,NotificationEntity.class,CartEntity.class,
    AddressEntity.class,PromoCodeEntity.class,com.nexacity.app.db.entity.SyncMetaEntity.class,com.nexacity.app.db.entity.FavoriteEntity.class,com.nexacity.app.db.entity.SearchHistoryEntity.class},
    version=1, exportSchema=false)
public abstract class NexaCityDatabase extends RoomDatabase {
    private static volatile NexaCityDatabase INSTANCE;
    public abstract UserDao userDao();
    public abstract ProductDao productDao();
    public abstract CategoryDao categoryDao();
    public abstract OrderDao orderDao();
    public abstract RestaurantDao restaurantDao();
    public abstract TaxiDao taxiDao();
    public abstract RentalDao rentalDao();
    public abstract EventDao eventDao();
    public abstract TicketDao ticketDao();
    public abstract CourseDao courseDao();
    public abstract PostDao postDao();
    public abstract ReviewDao reviewDao();
    public abstract MessageDao messageDao();
    public abstract NotificationDao notificationDao();
    public abstract CartDao cartDao();
    public abstract AddressDao addressDao();
    public abstract com.nexacity.app.db.dao.SyncMetaDao syncMetaDao();
    public abstract com.nexacity.app.db.dao.FavoriteDao favoriteDao();
    public static NexaCityDatabase get(Context ctx) {
        if (INSTANCE==null) synchronized(NexaCityDatabase.class) {
            if (INSTANCE==null) INSTANCE=Room.databaseBuilder(ctx.getApplicationContext(),
                NexaCityDatabase.class,"nexacity.db").fallbackToDestructiveMigration().build();
        }
        return INSTANCE;
    }
}