package com.LinkedInApp.connections_service.entity;

//import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.neo4j.core.schema.*;



@Data
@Node
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Person {
    @Id
    @GeneratedValue
    private Long id;

    private Long userId;

    private String name;





}
