package com.example.labassignment_electricbill_azmatunuzma;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {

    public static class Bill {
        public long id;
        public String month;
        public int units;
        public double total, rebate, finalCost;
    }

    public DBHelper(Context c) {
        super(c, "bills.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE bills (id INTEGER PRIMARY KEY AUTOINCREMENT, month TEXT, units INTEGER, " +
                "total REAL, rebate REAL, final_cost REAL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS bills");
        onCreate(db);
    }

    public static double calculateTotal(int units) {
        double total = 0;
        int rest = units;

        int b = Math.min(rest, 200);
        total += b * 0.218;
        rest -= b;

        b = Math.min(rest, 100);
        total += b * 0.334;
        rest -= b;

        b = Math.min(rest, 300);
        total += b * 0.516;
        rest -= b;

        total += rest * 0.546;
        return total;
    }

    public static double calculateFinal(double total, double rebatePct) {
        return total - (total * rebatePct / 100.0);
    }

    private ContentValues toValues(Bill b) {
        ContentValues v = new ContentValues();
        v.put("month", b.month);
        v.put("units", b.units);
        v.put("total", b.total);
        v.put("rebate", b.rebate);
        v.put("final_cost", b.finalCost);
        return v;
    }

    public long insert(Bill b) {
        return getWritableDatabase().insert("bills", null, toValues(b));
    }

    public int update(Bill b) {
        return getWritableDatabase().update("bills", toValues(b), "id=?",
                new String[]{String.valueOf(b.id)});
    }

    public int delete(long id) {
        return getWritableDatabase().delete("bills", "id=?",
                new String[]{String.valueOf(id)});
    }

    private Bill readRow(Cursor c) {
        Bill b = new Bill();
        b.id = c.getLong(0);
        b.month = c.getString(1);
        b.units = c.getInt(2);
        b.total = c.getDouble(3);
        b.rebate = c.getDouble(4);
        b.finalCost = c.getDouble(5);
        return b;
    }

    public List<Bill> getAll() {
        List<Bill> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM bills ORDER BY id DESC", null);
        while (c.moveToNext()) {
            list.add(readRow(c));
        }
        c.close();
        return list;
    }

    public Bill get(long id) {
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM bills WHERE id=?",
                new String[]{String.valueOf(id)});
        Bill b = c.moveToFirst() ? readRow(c) : null;
        c.close();
        return b;
    }
}