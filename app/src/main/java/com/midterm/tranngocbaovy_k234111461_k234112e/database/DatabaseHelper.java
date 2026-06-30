package com.midterm.tranngocbaovy_k234111461_k234112e.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.midterm.tranngocbaovy_k234111461_k234112e.models.CartItem;
import com.midterm.tranngocbaovy_k234111461_k234112e.models.Category;
import com.midterm.tranngocbaovy_k234111461_k234112e.models.OrderInfo;
import com.midterm.tranngocbaovy_k234111461_k234112e.models.PriceReport;
import com.midterm.tranngocbaovy_k234111461_k234112e.models.Product;
import com.midterm.tranngocbaovy_k234111461_k234112e.models.TopProduct;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "tiki_commerce.db";
    private static final int DB_VERSION = 2;

    public static final String TBL_CATEGORY = "Category";
    public static final String TBL_PRODUCT = "Product";
    public static final String TBL_USER = "User";
    public static final String TBL_CART = "Cart";
    public static final String TBL_ORDERS = "Orders";
    public static final String TBL_ORDER_DETAIL = "OrderDetail";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TBL_CATEGORY + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "tiki_id INTEGER UNIQUE)");

        db.execSQL("CREATE TABLE " + TBL_PRODUCT + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "category_id INTEGER, " +
                "name TEXT NOT NULL, " +
                "description TEXT, " +
                "image_url TEXT, " +
                "original_price REAL, " +
                "sale_price REAL, " +
                "rating REAL DEFAULT 0, " +
                "FOREIGN KEY(category_id) REFERENCES " + TBL_CATEGORY + "(id))");

        db.execSQL("CREATE TABLE " + TBL_USER + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT UNIQUE NOT NULL, " +
                "password TEXT NOT NULL, " +
                "full_name TEXT, " +
                "role TEXT DEFAULT 'user')");

        db.execSQL("CREATE TABLE " + TBL_CART + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER, " +
                "product_id INTEGER, " +
                "quantity INTEGER DEFAULT 1, " +
                "FOREIGN KEY(user_id) REFERENCES " + TBL_USER + "(id), " +
                "FOREIGN KEY(product_id) REFERENCES " + TBL_PRODUCT + "(id))");

        db.execSQL("CREATE TABLE " + TBL_ORDERS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER, " +
                "total_amount REAL, " +
                "status TEXT DEFAULT 'paid', " +
                "order_date TEXT, " +
                "FOREIGN KEY(user_id) REFERENCES " + TBL_USER + "(id))");

        db.execSQL("CREATE TABLE " + TBL_ORDER_DETAIL + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "order_id INTEGER, " +
                "product_id INTEGER, " +
                "quantity INTEGER, " +
                "price REAL, " +
                "FOREIGN KEY(order_id) REFERENCES " + TBL_ORDERS + "(id), " +
                "FOREIGN KEY(product_id) REFERENCES " + TBL_PRODUCT + "(id))");

        seedDefaultUsers(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("UPDATE " + TBL_USER + " SET username='customer', full_name='Customer', role='customer' WHERE username='employee'");
            Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TBL_USER + " WHERE username='customer'", null);
            boolean hasCustomer = c.moveToFirst() && c.getInt(0) > 0;
            c.close();
            if (!hasCustomer) {
                insertUser(db, "customer", "1234", "Customer", "customer");
            }
        }
    }

    private void seedDefaultUsers(SQLiteDatabase db) {
        insertUser(db, "admin", "1234", "Administrator", "admin");
        insertUser(db, "customer", "1234", "Customer", "customer");
    }

    private void insertUser(SQLiteDatabase db, String username, String password,
                            String fullName, String role) {
        ContentValues values = new ContentValues();
        values.put("username", username);
        values.put("password", password);
        values.put("full_name", fullName);
        values.put("role", role);
        db.insert(TBL_USER, null, values);
    }

    // --- Câu 2: INSERT Category ---
    public long insertCategory(String name, int tikiId) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("tiki_id", tikiId);
        return db.insertWithOnConflict(TBL_CATEGORY, null, values,
                SQLiteDatabase.CONFLICT_IGNORE);
    }

    // --- Câu 3: INSERT Product ---
    public long insertProduct(Product product) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("category_id", product.getCategoryId());
        values.put("name", product.getName());
        values.put("description", product.getDescription());
        values.put("image_url", product.getImageUrl());
        values.put("original_price", product.getOriginalPrice());
        values.put("sale_price", product.getSalePrice());
        values.put("rating", product.getRating());
        return db.insert(TBL_PRODUCT, null, values);
    }

    public List<Category> getAllCategories() {
        List<Category> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id, name, tiki_id FROM " + TBL_CATEGORY, null);
        while (c.moveToNext()) {
            Category cat = new Category();
            cat.setId(c.getInt(0));
            cat.setName(c.getString(1));
            cat.setTikiId(c.getInt(2));
            list.add(cat);
        }
        c.close();
        return list;
    }

    public int getCategoryCount() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TBL_CATEGORY, null);
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        return count;
    }

    public int getProductCount() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TBL_PRODUCT, null);
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        return count;
    }

    // --- Login ---
    public int login(String username, String password) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT id, role FROM " + TBL_USER + " WHERE username=? AND password=?",
                new String[]{username, password});
        if (c.moveToFirst()) {
            int userId = c.getInt(0);
            c.close();
            return userId;
        }
        c.close();
        return -1;
    }

    public String getUserRole(int userId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT role FROM " + TBL_USER + " WHERE id=?",
                new String[]{String.valueOf(userId)});
        String role = "user";
        if (c.moveToFirst()) role = c.getString(0);
        c.close();
        return role;
    }

    // --- Câu 4: Lazy loading - 10 sản phẩm/lần ---
    public List<Product> getProductsPage(int offset) {
        List<Product> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT * FROM " + TBL_PRODUCT + " ORDER BY id LIMIT 10 OFFSET ?";
        Cursor c = db.rawQuery(sql, new String[]{String.valueOf(offset)});
        list.addAll(cursorToProducts(c));
        c.close();
        return list;
    }

    // --- Câu 5: Tìm kiếm LIKE + lọc giá ---
    public List<Product> searchProducts(String keyword, double minPrice, double maxPrice) {
        List<Product> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT * FROM " + TBL_PRODUCT +
                " WHERE name LIKE ? AND sale_price BETWEEN ? AND ? ORDER BY name";
        Cursor c = db.rawQuery(sql, new String[]{
                "%" + keyword + "%",
                String.valueOf(minPrice),
                String.valueOf(maxPrice)
        });
        list.addAll(cursorToProducts(c));
        c.close();
        return list;
    }

    // --- Câu 6: Cart INSERT / UPDATE / DELETE ---
    public void addToCart(int userId, int productId) {
        SQLiteDatabase db = getWritableDatabase();
        Cursor c = db.rawQuery(
                "SELECT id, quantity FROM " + TBL_CART +
                        " WHERE user_id=? AND product_id=?",
                new String[]{String.valueOf(userId), String.valueOf(productId)});

        if (c.moveToFirst()) {
            int cartId = c.getInt(0);
            int qty = c.getInt(1) + 1;
            ContentValues values = new ContentValues();
            values.put("quantity", qty);
            db.update(TBL_CART, values, "id=?", new String[]{String.valueOf(cartId)});
        } else {
            ContentValues values = new ContentValues();
            values.put("user_id", userId);
            values.put("product_id", productId);
            values.put("quantity", 1);
            db.insert(TBL_CART, null, values);
        }
        c.close();
    }

    public void updateCartQuantity(int cartId, int newQuantity) {
        SQLiteDatabase db = getWritableDatabase();
        if (newQuantity <= 0) {
            db.delete(TBL_CART, "id=?", new String[]{String.valueOf(cartId)});
        } else {
            ContentValues values = new ContentValues();
            values.put("quantity", newQuantity);
            db.update(TBL_CART, values, "id=?", new String[]{String.valueOf(cartId)});
        }
    }

    public void removeFromCart(int cartId) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TBL_CART, "id=?", new String[]{String.valueOf(cartId)});
    }

    public List<CartItem> getCartItems(int userId) {
        List<CartItem> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT c.id, c.product_id, c.quantity, p.name, p.sale_price, p.image_url " +
                "FROM " + TBL_CART + " c JOIN " + TBL_PRODUCT + " p ON c.product_id = p.id " +
                "WHERE c.user_id = ?";
        Cursor c = db.rawQuery(sql, new String[]{String.valueOf(userId)});
        while (c.moveToNext()) {
            CartItem item = new CartItem();
            item.setId(c.getInt(0));
            item.setProductId(c.getInt(1));
            item.setQuantity(c.getInt(2));
            item.setProductName(c.getString(3));
            item.setPrice(c.getDouble(4));
            item.setImageUrl(c.getString(5));
            list.add(item);
        }
        c.close();
        return list;
    }

    // --- Câu 7: Checkout ---
    public long checkout(int userId) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            Cursor cartCursor = db.rawQuery(
                    "SELECT c.product_id, c.quantity, p.sale_price " +
                            "FROM " + TBL_CART + " c JOIN " + TBL_PRODUCT +
                            " p ON c.product_id = p.id WHERE c.user_id = ?",
                    new String[]{String.valueOf(userId)});

            double total = 0;
            List<CartItem> items = new ArrayList<>();
            while (cartCursor.moveToNext()) {
                CartItem item = new CartItem();
                item.setProductId(cartCursor.getInt(0));
                item.setQuantity(cartCursor.getInt(1));
                item.setPrice(cartCursor.getDouble(2));
                total += item.getPrice() * item.getQuantity();
                items.add(item);
            }
            cartCursor.close();

            if (items.isEmpty()) return -1;

            ContentValues orderValues = new ContentValues();
            orderValues.put("user_id", userId);
            orderValues.put("total_amount", total);
            orderValues.put("status", "paid");
            orderValues.put("order_date", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss",
                    Locale.getDefault()).format(new Date()));
            long orderId = db.insert(TBL_ORDERS, null, orderValues);

            for (CartItem item : items) {
                ContentValues detail = new ContentValues();
                detail.put("order_id", orderId);
                detail.put("product_id", item.getProductId());
                detail.put("quantity", item.getQuantity());
                detail.put("price", item.getPrice());
                db.insert(TBL_ORDER_DETAIL, null, detail);
            }

            db.delete(TBL_CART, "user_id=?", new String[]{String.valueOf(userId)});
            db.setTransactionSuccessful();
            return orderId;
        } finally {
            db.endTransaction();
        }
    }

    // --- Câu 8: Báo cáo giá theo danh mục ---
    public List<PriceReport> getPriceReportList() {
        List<PriceReport> list = new ArrayList<>();
        Cursor c = getPriceReportByCategory();
        while (c.moveToNext()) {
            PriceReport row = new PriceReport();
            row.setCategoryName(c.getString(0));
            row.setAveragePrice(c.getDouble(1));
            row.setLowestPrice(c.getDouble(2));
            row.setHighestPrice(c.getDouble(3));
            list.add(row);
        }
        c.close();
        return list;
    }

    public Cursor getPriceReportByCategory() {
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT c.name AS category_name, " +
                "AVG(p.sale_price) AS average_price, " +
                "MIN(p.sale_price) AS lowest_price, " +
                "MAX(p.sale_price) AS highest_price " +
                "FROM " + TBL_CATEGORY + " c " +
                "JOIN " + TBL_PRODUCT + " p ON c.id = p.category_id " +
                "GROUP BY c.id, c.name ORDER BY c.name";
        return db.rawQuery(sql, null);
    }

    // --- Câu 9: Top 10 sản phẩm tiềm năng ---
    public List<TopProduct> getTop10PotentialList() {
        List<TopProduct> list = new ArrayList<>();
        Cursor c = getTop10PotentialProducts();
        while (c.moveToNext()) {
            TopProduct row = new TopProduct();
            row.setProductName(c.getString(0));
            row.setOldPrice(c.getDouble(1));
            row.setNewPrice(c.getDouble(2));
            row.setAmountSaved(c.getDouble(3));
            list.add(row);
        }
        c.close();
        return list;
    }

    public Cursor getTop10PotentialProducts() {
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT name AS product_name, " +
                "original_price AS old_price, " +
                "sale_price AS new_price, " +
                "(original_price - sale_price) AS amount_saved " +
                "FROM " + TBL_PRODUCT +
                " WHERE rating >= 4.0 AND original_price > sale_price " +
                "ORDER BY amount_saved DESC LIMIT 10";
        return db.rawQuery(sql, null);
    }

    // --- Câu 10: Admin - đơn hàng đã thanh toán ---
    public List<OrderInfo> getPaidOrders(int limit, int offset) {
        List<OrderInfo> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT o.id, o.total_amount, o.order_date, u.username, u.full_name " +
                "FROM " + TBL_ORDERS + " o " +
                "INNER JOIN " + TBL_USER + " u ON o.user_id = u.id " +
                "WHERE o.status = 'paid' " +
                "ORDER BY o.order_date DESC LIMIT ? OFFSET ?";
        Cursor c = db.rawQuery(sql, new String[]{
                String.valueOf(limit), String.valueOf(offset)
        });
        while (c.moveToNext()) {
            OrderInfo order = new OrderInfo();
            order.setOrderId(c.getInt(0));
            order.setTotalAmount(c.getDouble(1));
            order.setOrderDate(c.getString(2));
            order.setUsername(c.getString(3));
            order.setFullName(c.getString(4));
            list.add(order);
        }
        c.close();
        return list;
    }

    private List<Product> cursorToProducts(Cursor c) {
        List<Product> list = new ArrayList<>();
        while (c.moveToNext()) {
            Product p = new Product();
            p.setId(c.getInt(c.getColumnIndexOrThrow("id")));
            p.setCategoryId(c.getInt(c.getColumnIndexOrThrow("category_id")));
            p.setName(c.getString(c.getColumnIndexOrThrow("name")));
            p.setDescription(c.getString(c.getColumnIndexOrThrow("description")));
            p.setImageUrl(c.getString(c.getColumnIndexOrThrow("image_url")));
            p.setOriginalPrice(c.getDouble(c.getColumnIndexOrThrow("original_price")));
            p.setSalePrice(c.getDouble(c.getColumnIndexOrThrow("sale_price")));
            p.setRating(c.getDouble(c.getColumnIndexOrThrow("rating")));
            list.add(p);
        }
        return list;
    }
}
