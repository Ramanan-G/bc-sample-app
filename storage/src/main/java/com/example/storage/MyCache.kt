package com.example.storage

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

interface MyCache<K, V> {
    fun get(key: K): V?
    fun put(key: K, value: V)

    fun clear()

    fun getAll(): List<V>

    fun observe(key: K): Flow<V?>
    fun observeAll(): Flow<List<V>>
}

class MyInMemoryCache<K, V> : MyCache<K, V> {
    private val _data = MutableStateFlow<Map<K, V>>(emptyMap())

    private val items: Flow<List<V>> = _data.map { map -> map.values.toList() }

    override fun put(key: K, value: V) {
        _data.update { it + (key to value) }
    }

    override fun get(key: K): V? {
        return _data.value[key]
    }

    override fun getAll(): List<V> = _data.value.values.toList()

    override fun observe(key: K): Flow<V?> {
        return _data.map { it[key] }
    }

    override fun observeAll() = items

    override fun clear() {
        _data.update { emptyMap() }
    }
}