package com.faustino.ritmocontrol.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `categories` (" +
                "`id` TEXT NOT NULL, " +
                "`name` TEXT NOT NULL, " +
                "`color` INTEGER NOT NULL, " +
                "`isArchived` INTEGER NOT NULL, " +
                "PRIMARY KEY(`id`))"
        )
        db.execSQL(
            "ALTER TABLE `tracked_activities` ADD COLUMN `categoryId` TEXT " +
                "REFERENCES `categories`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT"
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_tracked_activities_categoryId` " +
                "ON `tracked_activities` (`categoryId`)"
        )
    }
}
