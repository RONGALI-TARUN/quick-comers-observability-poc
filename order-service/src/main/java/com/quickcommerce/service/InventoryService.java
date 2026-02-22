package com.quickcommerce.service;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class InventoryService {
    public void reserveInventory(List<OrderRequest.Item> items) {
        // stubbed reserve
    }

    public void releaseInventory(List<OrderRequest.Item> items) {
        // stubbed release
    }
}
