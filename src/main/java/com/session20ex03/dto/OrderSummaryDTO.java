package com.session20ex03.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public class OrderSummaryDTO {

    private Double totalSpent;

    private List<String> purchasedItems;
}
