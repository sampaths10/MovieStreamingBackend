package com.example.demo.repository;

import com.example.demo.model.Movie;
import org.springframework.data.cassandra.repository.CassandraRepository;

public interface MovieRepository extends CassandraRepository<Movie, String> {
}
