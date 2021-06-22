![logo](assets/img/banner_top.png)

# Quickstart guide on how to implement an endpoint for an ECP service.

The aim of this quickstart guide is to provide a walk-through of the steps needed to implement a new endpoint for an ECP service.

We will use the `changeItemQuantity` operation, defined in the `orders` API definition, as a real world example.

# Steps

First things first, let's check the Story card created for this task.

![change_item_quantity_story.png](assets/img/change_item_quantity_story.png)

Looks pretty straight-forward, let's get cracking!

## Domain

We start from the Domain layer, with a TDD approach.

In the Domain Layer, according to the DDD approach, we have a Root Aggregate class called `Order`: the class is responsible for keeping its internal integrity.
Inside this Root Aggregate we have also Entities, like the `OrderItem` class. Entities will be responsible for performing operations that alters their internal state.

### OrderItem

Let's start by creating this method in the `OrderItem` class, located in the `orders-domain` module, inside the `aggregate` package.
For the time being we will throw a `NotImplementedException`.

```java
public void setQuantity(BigDecimal quantity)
{
  throw new NotImplementedException();
}
```

Then open the `OrderItemTest` class in the test package of the module, and add a test method for this.

```java
  @Test
  public void changeItemQuantityTest()
  {
    var item = OrderItem.newBuilder().build();

    assertThrows(NotImplementedException.class, () -> item.setQuantity(BigDecimal.TEN));
  }
```

Now run the test and check that it passes.

Perfect! Now let's update test and domain implementations to actually perform the operations for changing the quantity of the item according to the requirements and ACs defined in the Story.
The Story tasks us with exposing a functionality to update the quantity of the item in the order. We will receive a BigDecimal `quantity` value, and before setting it we will probably want to perform
the following validations:

- Quantity passed is not null.
- Check if the item has already been voided.
- Check if the can has its quantity changed.
- Check that the quantity we want to set is greater than 0.

Finally, we will be able to update the quantity of the item.

Let's write those test methods first.

```java
  @Test
  public void changeItemQuantityNullTest()
  {
    var item = OrderItem.newBuilder().orderItemId("123").build();
    
    assertThrows(NullPointerException.class, () -> item.setQuantity(BigDecimal.TEN));
  }


  @Test
  public void changeItemQuantityItemAlreadyVoidedTest()
  {
    var orderItemId = "444";

    var orderItem = OrderItem.newBuilder()
        .orderItemId(orderItemId)
        .catalogItem(CatalogItem.newBuilder().catalogItemId("1").quantityChangeAllowed(true).build())
        .voided(true)
        .build();

    assertThrows(EcpException.class, () -> orderItem.setQuantity(BigDecimal.TEN));
  }

  @Test
  public void changeItemQuantityNegativeValueTest()
  {
    var orderItemId = "444";

    var orderItem = OrderItem.newBuilder()
        .orderItemId(orderItemId)
        .catalogItem(CatalogItem.newBuilder().catalogItemId("1").quantityChangeAllowed(true).build())
        .voided(false)
        .build();

    assertThrows(EcpException.class, () -> orderItem.setQuantity(BigDecimal.valueOf(-10)));
  }

  @Test
  public void changeItemQuantityItemChangeQuantityNotAllowedTest()
  {
    var itemId = "444";

    var orderItem = OrderItem.newBuilder()
        .orderItemId(itemId)
        .catalogItem(CatalogItem.newBuilder().catalogItemId("1").quantityChangeAllowed(false).build())
        .build();

    assertThrows(EcpException.class, () -> orderItem.setQuantity(BigDecimal.TEN));
  }
```

Now let's update the original method in the `OrderItem` class and perform those validations.
We also want to return some custom Text Messages, so we have to update the `orders-text` module with the new messages we want.

###Adding texts

To add the messages used by our `Ecp Exception` we will leverage our `Ecp Text Generator Plugin`.

Open the yaml file included in that module, it's called `orders-text.yaml`.
For this Story we think we will need the following texts:

```yaml
textMessages:
  orders:
    order-change-item-quantity-other-state: "Impossible to change quantity for OrderItem ${orderItemId} in Order ${orderId}, Order is in state ${state}."
    order-change-item-quantity-item-not-present: "OrderItem is not present in the Order."
    order-change-item-quantity-less-than-zero: "Cannot change the quantity for OrderItem. Quantity is less than 0."
    order-change-item-quantity-not-allowed: "Quantity cannot be changed for OrderItem."
    order-change-item-already-voided: "OrderItem is already voided."
```

Let's quickly breakdown what is the meaning of this yaml file.

The first line, `textMessages`, must always be present.

The second line, `orders`, identifies the `group`, under which the messages will be logged for. This information will be present in the exception we throw.
We can have multiple groups and multiple messages for each group.

Then you will see a list of messages, where the `key` is the `code` of the message, and  the `value` is the actual message (including placeholders).

Once you're comfortable with the text messages you defined, compile the `orders-text` module in order to have access to the new methods.

Everything should compile. Now let's get back to the `OrderItem` class, where we can add those send those custom exception messages.

```java

  public void setQuantity(BigDecimal quantity)
  {
    Objects.requireNonNull(quantity);

    if (isVoided())
    {
      throw new EcpException(OrdersText.orderChangeItemAlreadyVoided());
    }

    if (!catalogItem.isQuantityChangeAllowed())
    {
      throw new EcpException(OrdersText.orderChangeItemQuantityNotAllowed());
    }

    if (quantity.compareTo(BigDecimal.ZERO) <= 0)
    {
      throw new EcpException(OrdersText.orderChangeItemQuantityLessThanZero());
    }

    throw new NotImplementedException();
  }
```

Looks good! Now let's run those tests and verify that everything is working as expected.

Now that everything is looking ok, let's write the test for the actual change in the item quantity, and perform the update in the `setQuantity` method in the `OrderItem` class.

```java
  @Test
  public void changeItemQuantityTest()
  {
    var itemId = "444";

    var orderItem = OrderItem.newBuilder()
            .orderItemId(itemId)
            .catalogItem(CatalogItem.newBuilder().catalogItemId("1").quantityChangeAllowed(true).build())
            .quantity(BigDecimal.ONE)
            .build();

    assertNotNull(orderItem);

    orderItem.setQuantity(BigDecimal.TEN);
    assertNotNull(orderItem);
    assertEquals(BigDecimal.TEN, orderItem.getQuantity());
  }
```

```java
  public void setQuantity(BigDecimal quantity)
  {
    Objects.requireNonNull(quantity);

    if (isVoided())
    {
      throw new EcpException(OrdersText.orderChangeItemAlreadyVoided());
    }

    if (!catalogItem.isQuantityChangeAllowed())
    {
      throw new EcpException(OrdersText.orderChangeItemQuantityNotAllowed());
    }

    if (quantity.compareTo(BigDecimal.ZERO) <= 0)
    {
      throw new EcpException(OrdersText.orderChangeItemQuantityLessThanZero());
    }

    this.quantity = quantity;
  }
```
We expect every test to pass. Once we verified this we are ready to move to the next class.

### OrderItems

The OrderItems class is responsible for keeping integrity of the Item List inside the Order.
We want to expose a method here to change the quantity of a specific item in the order, so we will have to perform the following validations:

- The `orderItemId` to identify the item must be not null.
- The `quantity` value must be not null.
- The item with id equals `orderItemId` must be present in the order.

Again, let's write those tests in the `OrderItemsTest` class.

```java
  @Test
  public void changeItemQuantityNullParametersTest()
  {
    var items = new OrderItems();

    var orderItemId = new OrderItemId("123");

    assertThrows(NullPointerException.class, () -> items.changeItemQuantity(null, BigDecimal.TEN));
    assertThrows(NullPointerException.class, () -> items.changeItemQuantity(orderItemId, null));
    assertThrows(NullPointerException.class, () -> items.changeItemQuantity(null, null));
  }

  @Test
  public void changeItemQuantityItemNotPresentTest()
  {
    var orderItemId = new OrderItemId("444");

    var items = new OrderItems();

    assertThrows(NotFoundException.class, () -> items.changeItemQuantity(orderItemId, BigDecimal.TEN));
  }

  @Test
  public void changeItemQuantityTest()
  {
    var orderItemId = "123";

    var orderItem = OrderItem.newBuilder()
            .catalogItem(CatalogItem.newBuilder().catalogItemId("456").quantityChangeAllowed(true).build())
            .orderItemId(orderItemId)
            .quantity(BigDecimal.ONE)
            .build();

    var items = new OrderItems();
    items.addOrderItem(orderItem);

    assertThrows(NotImplementedException.class, () -> items.changeItemQuantity(orderItemId, BigDecimal.TEN));
  }
```

And write the implementation to perform those validations:

```java
  public void changeItemQuantity(OrderItemId orderItemId, BigDecimal quantity)
  {
    Objects.requireNonNull(orderItemId);
    Objects.requireNonNull(quantity);

    if (!this.containsOrderItem(orderItemId))
    {
      throw new NotFoundException(OrdersText.orderChangeItemQuantityItemNotPresent());
    }

    throw new NotImplementedException();
  }
```

Let's run those tests and check that everything passes as expected. 
We can now call the method on the `OrderItem` class and update the test method to actually verify that the quantity has been changed.

```java
  @Test
  public void changeItemQuantityTest()
  {
    var orderItemId = "123";

    var orderItem = OrderItem.newBuilder()
            .catalogItem(CatalogItem.newBuilder().catalogItemId("456").quantityChangeAllowed(true).build())
            .orderItemId(orderItemId)
            .quantity(BigDecimal.ONE)
            .build();

    var items = new OrderItems();
    items.addOrderItem(orderItem);

    assertNotNull(items);
    assertEquals(BigDecimal.ONE, items.getItems().get(0).getQuantity());

    items.changeItemQuantity(new OrderItemId(orderItemId), BigDecimal.TEN);
    assertEquals(BigDecimal.TEN, items.getItems().get(0).getQuantity());
  }
```

```java
  public void changeItemQuantity(OrderItemId orderItemId, BigDecimal quantity)
  {
    Objects.requireNonNull(orderItemId);
    Objects.requireNonNull(quantity);

    if (!this.containsOrderItem(orderItemId))
    {
      throw new NotFoundException(OrdersText.orderChangeItemQuantityItemNotPresent());
    }

    itemList.stream()
            .filter(i -> i.getId().equals(Objects.requireNonNull(orderItemId)))
            .findFirst()
            .ifPresent(orderItem -> orderItem.setQuantity(quantity));
  }
```

But we don't want to throw a generic `NotFoundException` for this specific case. So we will take a small detour and define a custom Domain exception that we want to use when an item 
on which we want to perform an operation is not present in the order.


###Custom Exception

We want to create a specific Domain Exception as stated above. 
For this purpose we will need a custom Text Message `order-item-not-present`, and so we add the following lines to the `orders-text.yaml` file inside the `orders-text`module:

```yaml
textMessages:
  orders:
    [...]
    order-item-not-present: "OrderItem is not present in the order."
    order-change-item-quantity-item-not-present: "OrderItem is not present in the Order."
```

Now let's run a `mvn clean compile` command on this module to have the Text Message ready for use.
We then create a package `exception` in the `orders-domain` module, and write the following code (for which we will also write some tests, but not present in this guide. 
Please refer to the actual module in the service).

```java
public class UnknownOrderItemException extends EcpException
{
  private static final TextMessage defaultErrorMessage = OrdersText.orderItemNotPresent();

  public UnknownOrderItemException(TextMessage textMessage, Throwable cause)
  {
    super(textMessage, cause);
  }

  public UnknownOrderItemException(TextMessage textMessage)
  {
    this(textMessage, (Throwable) null);
  }

  public UnknownOrderItemException(Throwable cause)
  {
    this(defaultErrorMessage, cause);
  }

  public UnknownOrderItemException()
  {
    this(defaultErrorMessage, (Throwable) null);
  }

}
```

Now let's update the three references to the `NotFoundException` in the OrderItems class with the new `UnknownOrderItemException` we just defined.

Run all those tests again, and verify that everything passes.

###Order

We finally reached the `Order` class.  And again here we want to perform some validations before actually changing the quantity for the item in the Orders.
Ideally, we will want to peform the following checks:

- OrderItemId is not null.
- Quantity is not null.
- The order on which we are performing the operation is not in `COMPLETED` state.

And after performing the quantity change, we want to recalculate the totals.

As usual, let's write those tests.

```java

  @Test
  public void changeItemQuantityNullParametersTest()
  {
    var order = Order.newBuilder().orderId("66").build();

    var orderItemId = new OrderItemId("123");

    assertThrows(NullPointerException.class, () -> order.changeItemQuantity(null, BigDecimal.TEN));
    assertThrows(NullPointerException.class, () -> order.changeItemQuantity(orderItemId, null));
    assertThrows(NullPointerException.class, () -> order.changeItemQuantity(null, null));
  }


  @Test
  public void changeItemQuantityToFinalizedOrderTest()
  {
    var orderItemId = new OrderItemId("444");

    var orderItem = OrderItem.newBuilder()
            .orderItemId("444")
            .catalogItem(CatalogItem.newBuilder().catalogItemId("1").quantityChangeAllowed(true).build())
            .voided(false)
            .build();

    var items = new OrderItems();
    items.addOrderItem(orderItem);

    var order = Order.newBuilder()
            .orderId("123")
            .orderState(OrderStateEnum.COMPLETED)
            .items(items)
            .build();

    assertThrows(EcpException.class, () -> order.changeItemQuantity(orderItemId, BigDecimal.ONE));
  }

  @Test
  public void changeItemQuantity()
  {
    var orderItemId = new OrderItemId("n1");

    var order = Order.newBuilder()
            .orderId("123")
            .orderState(OrderStateEnum.BASKET)
            .build();

    var item = createDummyOrderItem("n1", BigDecimal.ONE, BigDecimal.ONE);

    order.addOrderItem(item);

    assertNotNull(order);

    assertThrows(NotImplementedException.class, () -> order.changeItemQuantity(orderItemId, BigDecimal.valueOf(2)));
  }
```

And the corresponding implementation

```java
  public void changeItemQuantity(OrderItemId orderItemId, BigDecimal quantity)
  {
    Objects.requireNonNull(orderItemId);
    Objects.requireNonNull(quantity);

    if (isOrderFinalized())
    {
      throw new EcpException(OrdersText.orderChangeItemQuantityOtherState(orderItemId.toString(), getId(), orderState));
    }

    throw new NotImplementedException();
  }
```

We expect that all the tests will run, and this leaves us with the actual implementation in the `Order` class.
Let's update both the test method and the actual implementation.

```java
  @Test
  public void changeItemQuantity()
  {
    var orderItemId = new OrderItemId("n1");

    var order = Order.newBuilder()
            .orderId("123")
            .orderState(OrderStateEnum.BASKET)
            .build();

    var item = createDummyOrderItem("n1", BigDecimal.ONE, BigDecimal.ONE);

    order.addOrderItem(item);

    assertNotNull(order);

    assertEquals(BigDecimal.ONE, order.getItems().getItemById(item.getId()).getQuantity());

    item = createDummyOrderItem("n1", BigDecimal.ONE, BigDecimal.valueOf(2));

    order.changeItemQuantity(orderItemId, BigDecimal.valueOf(2));

    assertNotNull(order);
    assertEquals(BigDecimal.valueOf(2), order.getItems().getItemById(item.getId()).getQuantity());
    assertEquals(2, order.getTotals().getItemCount());
  }
```

```java
  public void changeItemQuantity(OrderItemId orderItemId, BigDecimal quantity)
  {
    Objects.requireNonNull(orderItemId);
    Objects.requireNonNull(quantity);

    if (isOrderFinalized())
    {
      throw new EcpException(OrdersText.orderChangeItemQuantityOtherState(orderItemId.toString(), getId(), orderState));
    }

    items.changeItemQuantity(orderItemId, quantity);

    // TODO: take into account the currency of the authorized payment
    totals = totals.newBuilderFromInstance()
            .itemCount(items.getActiveItemsCount())
            .amount(new CurrencyAmount(Currency.getInstance("EUR"), items.getAmount()))
            .amountWithoutTax(new CurrencyAmount(Currency.getInstance("EUR"), items.getAmountWithoutTax()))
            .build();
  }
```

Perfect! Now we should be able to run all the tests and still get a successful execution!

Next step, Application layer!

## Application Layer

As the endpoint for change quantity was already present in the API definition, our ECP OpenAPI generators 
should have already created some required classes: what we need to do is creating the Command Handler Implementation
and wire it in the AutoConfig class.

We have to perform an operation on the order, so potentially we will have to have access to the repository, to retrieve the order.

Let's write some tests first!

```java
public class ChangeItemQuantityCommandHandlerImplTest extends BaseHandlerTest
{
  @MockBean
  private OrdersRepository repository;

  @Autowired
  private ChangeItemQuantityCommandHandlerImpl handler;

  @Test
  public void changeItemQuantityFailedOrderNotFoundTest()
  {
    when(repository.findById(any())).thenReturn(Optional.empty());

    var request = ChangeItemQuantityCommand.builder()
            .orderId("123")
            .entityVersion(1)
            .orderItemId("456")
            .quantity(BigDecimal.TEN)
            .build();

    assertThrows(EcpException.class, () -> handler.execute(request));
  }

  @Test
  public void changeItemQuantityOkayTest()
  {
    String catalogId = "66";
    String orderId = "123";
    String itemId = "1";

    CatalogItem catalogItem = CatalogItem
            .newBuilder()
            .catalogId(catalogId)
            .catalogItemId(itemId)
            .quantityChangeAllowed(true)
            .build();

    OrderItem orderItem = OrderItem.newBuilder()
            .orderItemId(itemId)
            .catalogItem(catalogItem)
            .quantity(BigDecimal.ONE)
            .build();

    OrderItems orderItemList = new OrderItems();
    orderItemList.addOrderItem(orderItem);

    when(repository.findById(any(), anyInt()))
            .thenReturn(Optional.of(Order.newBuilder().orderId(orderId).items(orderItemList).build()));
    when(repository.save(any())).then(returnsFirstArg());

    var request = ChangeItemQuantityCommand.builder()
            .orderId(orderId)
            .entityVersion(1)
            .orderItemId(itemId)
            .quantity(BigDecimal.TEN)
            .build();

    var response = handler.execute(request);
    assertNotNull(response);

    var orderDto = response.getOrderDto();
    assertNotNull(orderDto);
    assertEquals(orderId, orderDto.getOrderId());
    assertEquals(itemId, orderDto.getItems().get(0).getItem().getItemId());
    assertEquals(BigDecimal.TEN, orderDto.getItems().get(0).getQuantity());
  }

}
```

```java
public class ChangeItemQuantityCommandHandlerImpl implements ChangeItemQuantityCommandHandler
{
  private static final Logger logger = LoggerFactory.getLogger(ChangeItemQuantityCommandHandlerImpl.class);

  private final OrdersRepository repository;
  private final OrderMapper mapper;

  public ChangeItemQuantityCommandHandlerImpl(OrdersRepository repository, OrderMapper mapper)
  {
    this.repository = repository;
    this.mapper = mapper;
  }

  @Override
  public ChangeItemQuantityCommandResponse execute(ChangeItemQuantityCommand command)
  {
    logger.trace("ChangeItemQuantityCommandHandlerImpl::execute");

    logger.trace("lookup order");
    var order = repository
            .findById(new OrderId(command.getOrderId()), command.getEntityVersion())
            .orElseThrow(() -> new NotFoundException(OrdersText.orderNotFound(command.getOrderId())));

    logger.trace("update item quantity");
    order.changeItemQuantity(new OrderItemId(command.getOrderItemId()), command.getQuantity());

    logger.trace("persist order");
    var persistedOrder = repository.save(order);

    logger.trace("ChangeItemQuantityCommandHandlerImpl::execute return order response");
    return ChangeItemQuantityCommandResponse.builder()
            .orderDto(mapper.convertToDto(persistedOrder))
            .build();
  }
}
```

```java
  @Bean
  ChangeItemQuantityCommandHandler changeItemQuantityCommandHandler(
          OrdersRepository repository,
          OrdersCommandDispatcher dispatcher,
          OrderMapper mapper
  )
  {
    logger.debug("Create ChangeItemQuantityCommandHandler");
    var handler = new ChangeItemQuantityCommandHandlerImpl(repository, mapper);
    dispatcher.registerHandler(handler);
    return handler;
  }
```

## Service ITs

We also need to extend the Integration Tests to validate this change quantity endpoint. Let's add a utility method in the test class.

```java
  private OrderDto changeItemQuantity(OrderDto orderDto, String itemId, BigDecimal quantity) throws Exception
  {
    var changeItemQuantityCommand = ChangeItemQuantityCommand.builder()
            .orderId(orderDto.getOrderId())
            .orderItemId(itemId)
            .entityVersion(orderDto.getMetadata().getEntityVersion())
            .quantity(quantity)
            .build();

    var changeResponse = (ChangeItemQuantityCommandResponse) client.dispatch(changeItemQuantityCommand).get();

    assertNotNull(changeResponse);
    var responseDto = changeResponse.getOrderDto();
    assertNotNull(responseDto);

    var lastOrderItem = responseDto.getItems().get(responseDto.getItems().size() - 1);

    assertNotNull(lastOrderItem);
    assertEquals(itemId, lastOrderItem.getOrderItemId());
    assertEquals(quantity, lastOrderItem.getQuantity());

    return responseDto;
  }
```

And now update the basic flow test method to perform also the quantity change.

```java
  @Test
  public void basicOrderInteractionIT() throws Exception
  {
    [...]

    var orderItemId = retrievedOrder.getItems().get(0).getOrderItemId();

    var orderWithChangedQuantity = changeItemQuantity(retrievedOrder, orderItemId, BigDecimal.valueOf(5));

    var tenderId = "EUR";
    var authorizedAmount = BigDecimal.TEN;

    var orderWithPayment = addPayment(orderWithChangedQuantity, tenderId, authorizedAmount);

    [...]
        
  }
```

We have now reached the end of this Story handling: if we run the `mvn clean install` command we now expect the service to build,
the code coverage to be satisfied.