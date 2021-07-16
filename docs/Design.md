# Orders Service

## Status

|Date|Author|Status|Description|
|---|---|---|---|
|23/04/2021|ES|Draft|Initial working draft|
|16/07/2021|EN|Draft|Changed `SUBMITTED` to `ACCEPTED` orderState|

## Domain model

### Root aggregate

* Order

### Entities

* Order
* OrderItem
* OrderPayment

### Value objects

* Item (a.k.a CatalogItem)
* OrderTotal
* Tax (used in OrderItem & Order)
* Tender

### Commands

* create
* cancel
* addItem
* voidItem
* changeItemQuantity
* changeItemUnitPrice
* addPayment
* voidPayment

### Queries

* getOrder

```plantuml
@startuml
object Order <<Root aggregate>> {
  + String orderId
    OrderItem items[]
    OrderPayment payments[]
    OrderTotal totals
    OrderStateEnum orderState
    Map attributes
    Metadata metadata
}

object OrderStateEnum {
  - BASKET
  - CHECKOUT
  - ACCEPTED
  - EXPIRED
  - CANCELLED
  - COMPLETED
}

object OrderItem <<Entity>> {
  + String orderItemId
    Item catalogItem
    Amount unitPrice
    number quantity
    Amount amountWithoutTax
    Amount amount
    Tax taxes[]
    boolean voided
    Map attributes
}

object OrderPayment <<Entity>> {
  + orderPaymentId
    Amount authorizedAmount
    Tender tender
    boolean voided
    Map attributes
}

object Tax {
    Amount taxAmount
    number taxRate
    String rateType
    String taxGroup
    String indicator
    Map attributes
}

object OrderTotal {
  Amount discountAmount
  Amount amountWithoutTax
  Amount amount
  number itemCount
  Tax taxes[]
}

object Item {
  + String catalogId
  + String itemId
    NLSText description[]
    String aliases[]
    boolean quantityRequired
    boolean quantityAllowed
    number minimumQuantity
    number maximumQuantity
    boolean quantityChangeAllowed
    UnitOfMeasure salesUnitOfMeasure
    boolean priceEntryRequired
    boolean priceChangeAllowed
    Amount priceChangeMinimumAmount
    Amount priceChangeMaximumAmount
    boolean blockedForSale
    number customerMinimumAge
    number operatorMinimumAge
    String linkedItems[]
    boolean isDepositItem
    Map attributes
}

object Tender {
  + String tenderId
    NLSText description[]
    String currencyCode
    Map attributes
}

object NLSText {
   String languageCode
   String text
}

object Metadata {
  String modelVersion
  String entityVersion
  DateTime creationTimestamp
  DateTime lastModificationTimestamp
  String lastModificationUser
}

Order *-- "n" OrderItem
Order *-- "n" OrderPayment
Order *-- "1" OrderTotal
Order *-- "1" OrderStateEnum
Order *-- "1" Metadata
OrderItem *-- "n" Tax
OrderItem *-- "1" Item
OrderPayment *-- "1" Tender
OrderTotal *-- "n" Tax
Item *-- "1" NLSText
Tender *-- "1" NLSText
@enduml
```

## Overview

```plantuml
@startuml
skinparam componentStyle rectangle

package "Mapper" {
  [OrderMapper] as mapper
}

package "Mongo Repository" {
    [OrderRepositoryImpl] as repository
}

package "Application" {
  [dispatcher]
  [createOrderCommand]
  [getOrderQuery]
  [addOrderItemCommand]

  [OrderRepository]
}

package "Domain" {
  [Order] *-- "n" [OrderItem]
  Order *-- "n" [OrderPayment]
  Order *-- "1" [OrderTotal]

  [OrderFactory] --> [Order]
  [OrderItemFactory] --> [OrderItem]

  [itemService]
  [priceService]
}

package "gateways" {
    [DummyItemPriceServiceImpl]
}

Controller --> dispatcher

dispatcher --> [createOrderCommand]
dispatcher --> [getOrderQuery]
dispatcher --> [addOrderItemCommand]

createOrderCommand --> OrderFactory
createOrderCommand --> OrderRepository

getOrderQuery --> OrderRepository

addOrderItemCommand --> OrderItemFactory
addOrderItemCommand --> OrderRepository

OrderRepository --> repository

OrderItemFactory --> itemService
OrderItemFactory --> priceService

itemService --> DummyItemPriceServiceImpl
priceService --> DummyItemPriceServiceImpl

mapper .. repository
mapper .. createOrderCommand
mapper .. getOrderQuery
mapper .. addOrderItemCommand
@enduml
```

## Stories/Tasks

### B-57936

* Create orders service from archetype
* Decide domain model + markdown document
* Move order-openapi.yaml to the order service
* Update API endpoints & models

### B-59610

* Implement order domain POJO's
* Implement order factory
* Implement mapper orderDTO - order domain model
* Implement mongo orderRepository
* Implement command handler for create order (call order factory and persist to the orderRepository)
* Implement the get order query handler (query the orderRepository)
* Implement OrderItemFactory
* Implement priceService (interface + minimal dummy Impl)
* Implement itemService (interface + minimal dummy Impl)
* Implement add item operation in the domain (e.g. update items, update total)
* Implement command handler for addItem
