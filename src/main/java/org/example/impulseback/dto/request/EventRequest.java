package org.example.impulseback.dto.request;
import jakarta.validation.constraints.*; import org.example.impulseback.entity.EventVisibility; import java.time.LocalDateTime;
public record EventRequest(@NotBlank @Size(max=200) String title,@Size(max=5000) String description,@NotNull LocalDateTime startDateTime,LocalDateTime endDateTime,String address,Double latitude,Double longitude,String imageUrl,@NotNull EventVisibility visibility){}
