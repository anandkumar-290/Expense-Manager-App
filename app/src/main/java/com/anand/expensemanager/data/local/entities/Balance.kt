package com.anand.expensemanager.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    foreignKeys = [ForeignKey(
        entity = User::class,
        parentColumns = ["id"], // Assuming User primary key is 'id'
        childColumns = ["userId"],
        onDelete = ForeignKey.CASCADE // Or another action like SET_NULL, RESTRICT
    )],
    indices = [Index(value = ["userId"])]
)
data class Balance(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0, // Changed to Int
    val userId: Int, // Stores the ID of the user this balance belongs to
    val amount: Double // Assuming you want an amount field for the balance
    // Add other relevant fields for a balance, e.g., currency, lastUpdated
)
