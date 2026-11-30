package com.LinkedInApp.connections_service.repository;

import com.LinkedInApp.connections_service.entity.Person;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Optional;

@Repository
public interface PersonRepository extends Neo4jRepository<Person, Long> {

    Optional<Person> findByUserId(Long userId);

    @Query("""
            MATCH (personA:Person)-[request:REQUESTED_TO]->(personB:Person)
            WHERE personA.userId=$senderId AND personB.userId=$receiverId
            RETURN count(request)>0
            """)
    boolean requestAlreadySent(Long senderId, Long receiverId);

    @Query("""
            MATCH (personA:Person)-[request:CONNECTED_TO]->(personB:Person)
            WHERE personA.userId=$senderId AND personB.userId=$receiverId
            RETURN count(request)>0
            """)
    boolean alreadyConnected(Long senderId, Long receiverId);

    @Query("""
            MATCH (personA:Person),(personB:Person)
            WHERE personA.userId=$senderId AND personB.userId=$receiverId
            CREATE (personA)-[:REQUESTED_TO]->(personB)
            """)
    void addConnectionRequest(Long senderId, Long receiverId);

    @Query("""
            MATCH (personA:Person)-[request:REQUESTED_TO]->(personB:Person)
            WHERE personA.userId=$senderId AND personB.userId=$receiverId
            DELETE request
            CREATE (personA)-[:CONNECTED_TO]->(personB)
            """)
    void acceptConnectionRequest(Long senderId, Long receiverId);

    @Query("""
            MATCH (personA:Person)-[request:REQUESTED_TO]->(personB:Person)
            WHERE personA.userId=$senderId AND personB.userId=$receiverId
            DELETE request
            """)
    void rejectConnectionRequest(Long senderId, Long receiverId);


    @Query("""
        match(personA:Person)-[:CONNECTED_TO]-(personB:Person)
        where personA.userId=$userId
        return distinct personB
    """)
    List<Person> getFirstDegreeConnections(@Param("userId") Long userId);

    @Query("""
        match(personA:Person)-[:CONNECTED_TO]-(personB:Person)-[:CONNECTED_TO]-(personC:Person)
        where personA.userId=$userId
        and not (personA:Person)-[:CONNECTED_TO]-(personC:Person)
        return distinct personC
    """)
    List<Person> getSecondDegreeConnections(@Param("userId") Long userId);

    @Query("""
        match(personA:Person)-[:CONNECTED_TO*3]-(personD:Person)
        where personA.userId=$userId
        and not (personA:Person)-[:CONNECTED_TO]-(personD:Person)
        return distinct personD
    """)
    List<Person> getThirdDegreeConnections(@Param("userId") Long userId);

}
