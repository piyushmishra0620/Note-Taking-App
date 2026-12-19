package com.example.note.navigation

import kotlinx.serialization.Serializable
import androidx.navigation3.runtime.NavKey
import java.io.Serializable as JavaSerializable

@Serializable
sealed interface AppScreen: NavKey,JavaSerializable

@Serializable
data object Notes: AppScreen

@Serializable
data object Todos: AppScreen

@Serializable
data class Note(val id:Int?,val initialTitle:String,val initialContent:String,val createdAt:Long?=null,val pinned:Boolean): AppScreen

@Serializable
data object Search: AppScreen
