package com.nutrimatch.dao;

import com.nutrimatch.exception.DatabaseConnectionException;

import java.util.List;

/**
 * Generic Data Access Object (DAO) interface defining fundamental CRUD/query contracts.
 * Demonstrates Java Generics (IBaseDAO<T, ID>) for clean, type-safe data access abstraction.
 *
 * @param <T>  Entity model type
 * @param <ID> Primary key identifier type
 */
public interface IBaseDAO<T, ID> {

    /**
     * Finds a single entity by its primary key identifier.
     *
     * @param id Primary key value
     * @return Entity instance if found, or null
     * @throws DatabaseConnectionException on database access error
     */
    T findById(ID id) throws DatabaseConnectionException;

    /**
     * Retrieves all entities in the database table.
     *
     * @return List of all entity instances
     * @throws DatabaseConnectionException on database access error
     */
    List<T> findAll() throws DatabaseConnectionException;
}
