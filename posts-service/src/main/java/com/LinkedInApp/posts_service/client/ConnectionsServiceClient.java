package com.LinkedInApp.posts_service.client;



import com.LinkedInApp.posts_service.dto.PersonDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name= "connections-service", path="/connections/core")
public interface ConnectionsServiceClient {

    @GetMapping("/{userId}/first-degree")
    public List<PersonDTO> getFirstDegreeConnections(@PathVariable Long userId);

    @GetMapping("/{userId}/second-degree")
    public List<PersonDTO> getSecondDegreeConnections(@PathVariable Long userId);

    @GetMapping("/{userId}/third-degree")
    public List<PersonDTO> getThirdDegreeConnections(@PathVariable Long userId);

}
