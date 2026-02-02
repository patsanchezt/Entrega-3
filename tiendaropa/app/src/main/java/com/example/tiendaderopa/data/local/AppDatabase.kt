package com.example.tiendaderopa.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.tiendaderopa.data.local.dao.OrderDao
import com.example.tiendaderopa.data.local.dao.ProductDao
import com.example.tiendaderopa.data.local.dao.UserDao
import com.example.tiendaderopa.data.model.Order
import com.example.tiendaderopa.data.model.OrderItem
import com.example.tiendaderopa.data.model.Product
import com.example.tiendaderopa.data.model.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [Product::class, User::class, Order::class, OrderItem::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun userDao(): UserDao
    abstract fun orderDao(): OrderDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tienda_database"
                )
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateDatabase(database)
                    }
                }
            }
        }

        private suspend fun populateDatabase(database: AppDatabase) {
            val productDao = database.productDao()
            val userDao = database.userDao()

            // Insert sample products
            productDao.insert(Product(name = "Camiseta Básica", description = "Camiseta de algodón 100%", price = 15000.0, stock = 50, category = "Camisetas"))
            productDao.insert(Product(name = "Pantalón Jeans", description = "Pantalón vaquero clásico", price = 35000.0, stock = 30, category = "Pantalones"))
            productDao.insert(Product(name = "Chaqueta Cuero", description = "Chaqueta de cuero sintético", price = 55000.0, stock = 20, category = "Chaquetas"))
            productDao.insert(Product(name = "Vestido Verano", description = "Vestido floral ligero", price = 28000.0, stock = 25, category = "Vestidos"))
            productDao.insert(Product(name = "Zapatillas Deportivas", description = "Zapatillas para running", price = 45000.0, stock = 40, category = "Calzado"))
            productDao.insert(Product(name = "Camisa Formal", description = "Camisa de vestir", price = 25000.0, stock = 35, category = "Camisas"))
            productDao.insert(Product(name = "Falda Midi", description = "Falda hasta la rodilla", price = 22000.0, stock = 28, category = "Faldas"))
            productDao.insert(Product(name = "Suéter Lana", description = "Suéter tejido de lana", price = 32000.0, stock = 22, category = "Suéteres"))

            // Insert manager user
            userDao.insert(User(rut = "11111111-1", username = "gestor", password = "gestor123", isManager = true))
        }
    }
}
