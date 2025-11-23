package ua.chnu.tobaccoshop.inventory.grpc;

import io.quarkus.grpc.GrpcService;
import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import ua.chnu.tobaccoshop.inventory.model.InventoryItem;
import ua.chnu.tobaccoshop.inventory.repository.InventoryRepository;

import java.util.Optional;

@GrpcService
public class InventoryGrpcServiceImpl implements InventoryService {

    @Inject
    InventoryRepository inventoryRepository;

    @Override
    public Uni<CheckAvailabilityResponse> checkAvailability(CheckAvailabilityRequest request) {
        boolean available = inventoryRepository.checkAvailability(
                request.getProductId(),
                request.getQuantity()
        );

        Optional<InventoryItem> item = inventoryRepository.findByProductId(request.getProductId());
        int availableQty = item.map(InventoryItem::getAvailableQuantity).orElse(0);

        return Uni.createFrom().item(
                CheckAvailabilityResponse.newBuilder()
                        .setAvailable(available)
                        .setAvailableQuantity(availableQty)
                        .build()
        );
    }

    @Override
    public Uni<ReserveStockResponse> reserveStock(ReserveStockRequest request) {
        boolean reserved = inventoryRepository.reserveStock(
                request.getProductId(),
                request.getQuantity()
        );

        ReserveStockResponse.Builder responseBuilder = ReserveStockResponse.newBuilder()
                .setReserved(reserved);

        if (reserved) {
            responseBuilder.setMessage("Stock reserved successfully");
        } else {
            responseBuilder.setMessage("Insufficient stock");
        }

        return Uni.createFrom().item(responseBuilder.build());
    }

    @Override
    public Uni<ReleaseStockResponse> releaseStock(ReleaseStockRequest request) {
        boolean released = inventoryRepository.releaseStock(
                request.getProductId(),
                request.getQuantity()
        );

        return Uni.createFrom().item(
                ReleaseStockResponse.newBuilder()
                        .setReleased(released)
                        .build()
        );
    }

    @Override
    public Uni<GetInventoryResponse> getInventory(GetInventoryRequest request) {
        Optional<InventoryItem> item = inventoryRepository.findByProductId(request.getProductId());

        if (item.isPresent()) {
            InventoryItem inventoryItem = item.get();
            return Uni.createFrom().item(
                    GetInventoryResponse.newBuilder()
                            .setProductId(inventoryItem.getProductId())
                            .setQuantity(inventoryItem.getQuantity())
                            .setWarehouse(inventoryItem.getWarehouse())
                            .setReservedQuantity(inventoryItem.getReservedQuantity())
                            .build()
            );
        }

        return Uni.createFrom().failure(new RuntimeException("Inventory not found"));
    }
}