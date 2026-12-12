package com.homnay.todo

import android.app.Application
import com.homnay.todo.data.Repo

class TodoApp : Application() {
    val repo: Repo by lazy { Repo(this) }
}
