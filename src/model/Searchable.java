package model;

import java.util.List;
import java.util.Map;

/**
 * Searchable interface, supports generics
 */
public interface Searchable<T> {
    /**
     * Search by keyword
     * @param keyword Search keyword
     * @return List of matching T-type objects
     */
    List<T> search(String keyword);
    
    /**
     * Find by ID
     * @param id Object ID
     * @return Matching T-type object
     */
    T findById(String id);
    
    /**
     * Filter by criteria
     * @param criteria Filter criteria map
     * @return List of matching T-type objects
     */
    List<T> filterByCriteria(Map<String, Object> criteria);
}
