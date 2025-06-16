package com.netflix.conductor.core.utils;


import java.util.*;
import java.util.function.*;
import java.util.stream.*;

/**
 * Utility class for intelligent stream processing. Automatically switches
 * between stream and parallelStream based on collection size.
 */
public class SmartStreams {

    private static final int DEFAULT_PARALLEL_THRESHOLD = 10_000;

    /**
     * Returns a stream or parallel stream based on the collection size.
     *
     * @param collection the input collection
     * @param <T>        the element type
     * @return stream or parallelStream depending on size threshold
     */
    public static <T> Stream<T> smartStream(Collection<T> collection) {
        return smartStream(collection, DEFAULT_PARALLEL_THRESHOLD);
    }

    /**
     * Returns a stream or parallel stream based on the collection size and custom threshold.
     *
     * @param collection the input collection
     * @param threshold  threshold above which parallelStream will be used
     * @param <T>        the element type
     * @return stream or parallelStream depending on size threshold
     */
    public static <T> Stream<T> smartStream(Collection<T> collection, int threshold) {
        if (collection == null) return Stream.empty();
        return (collection.size() >= threshold)
                ? collection.parallelStream()
                : collection.stream();
    }

    /**
     * Collects results into a Set using a smart stream.
     *
     * @param collection the input collection
     * @param filter     filter predicate
     * @param mapper     mapping function
     * @param <T>        input element type
     * @param <R>        result element type
     * @return a Set of mapped results
     */
    public static <T, R> Set<R> smartToSet(Collection<T> collection,
                                           Predicate<T> filter,
                                           Function<T, R> mapper) {
        return smartToSet(collection, filter, mapper, DEFAULT_PARALLEL_THRESHOLD);
    }

    public static <T, R> Set<R> smartToSet(Collection<T> collection,
                                           Predicate<T> filter,
                                           Function<T, R> mapper,
                                           int threshold) {
        return smartStream(collection, threshold)
                .filter(filter)
                .map(mapper)
                .collect(Collectors.toSet());
    }

    /**
     * Collects results into a List using a smart stream.
     *
     * @param collection the input collection
     * @param filter     filter predicate
     * @param mapper     mapping function
     * @param <T>        input element type
     * @param <R>        result element type
     * @return a List of mapped results
     */
    public static <T, R> List<R> smartToList(Collection<T> collection,
                                             Predicate<T> filter,
                                             Function<T, R> mapper) {
        return smartToList(collection, filter, mapper, DEFAULT_PARALLEL_THRESHOLD);
    }

    public static <T, R> List<R> smartToList(Collection<T> collection,
                                             Predicate<T> filter,
                                             Function<T, R> mapper,
                                             int threshold) {
        return smartStream(collection, threshold)
                .filter(filter)
                .map(mapper)
                .collect(Collectors.toList());
    }
}
