package com.gestionpaiements.app.service;

import com.gestionpaiements.app.model.BaseEntity;

/**
 * Base service interface.
 * @param <T> entity type
 */
public interface BaseService<T extends BaseEntity> {
    void save(T entity);
    T findById(Long id);
    void update(T entity);
    void delete(T entity);
}