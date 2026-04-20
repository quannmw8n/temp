# Saga Pattern Sample (Spring Boot + Java 21)

Project này minh hoạ **Saga Orchestration** trong kiến trúc microservices bằng Java 21 và Spring Boot.

## Các service minh hoạ

- `OrderService`: tạo/confirm/cancel order.
- `InventoryService`: reserve/release tồn kho.
- `PaymentService`: charge/refund thanh toán.
- `SagaOrchestratorService`: điều phối luồng giao dịch phân tán và compensation theo thứ tự ngược.

## Luồng Saga mẫu

1. Tạo order ở trạng thái `PENDING`.
2. Reserve inventory.
3. Charge payment.
4. Confirm order.

Nếu bước nào lỗi, orchestrator chạy compensation cho các bước đã hoàn thành:

- Refund payment (nếu đã charge).
- Release inventory (nếu đã reserve).
- Cancel order.

## Chạy ứng dụng

Yêu cầu: Java 21+, Maven 3.9+.

```bash
mvn spring-boot:run
```

Ứng dụng chạy mặc định tại `http://localhost:8080`.

## API demo

### 1) Tạo order theo Saga

`POST /api/orders/saga`

Ví dụ request:

```json
{
  "orderId": "order-100",
  "customerId": "customer-1",
  "itemId": "ITEM-1",
  "quantity": 2,
  "failAtStage": "NONE"
}
```

`failAtStage` hỗ trợ:
- `NONE`
- `INVENTORY`
- `PAYMENT`

### 2) Xem trạng thái order

`GET /api/orders/{orderId}`

### 3) Xem trạng thái service state

- `GET /api/state/inventory/{itemId}`
- `GET /api/state/payments/{orderId}`

### 4) Reset state demo

`DELETE /api/state/reset`

## Test

Chạy test:

```bash
mvn test
```

Test bao gồm:
- flow thành công (`COMPLETED`)
- flow thất bại ở bước payment và được bù (`COMPENSATED`)