package com.surakshaai.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        Guardian::class,
        SosEvent::class,
        CrimeReport::class,
        TrustedDevice::class
    ],
    version = 2,
    exportSchema = false
)
abstract class PanicSafeDatabase : RoomDatabase() {
    abstract fun guardianDao(): GuardianDao
    abstract fun sosEventDao(): SosEventDao
    abstract fun crimeReportDao(): CrimeReportDao
    abstract fun trustedDeviceDao(): TrustedDeviceDao
}

