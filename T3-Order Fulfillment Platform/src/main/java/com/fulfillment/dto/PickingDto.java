package com.fulfillment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PickingDto {
    private Long pickingListId;
    private Long orderId;
    private Long assignedToUserId;
    private String notes;

    @Builder.Default
    private Map<Long, Integer> pickedQuantities = new HashMap<>();
}
