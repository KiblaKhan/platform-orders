![logo](assets/img/banner_top.png)

# Quickstart guide on how to implement an endpoint for an ECP service.

The aim of this quickstart guide is to provide an example of the steps needed to implement a new endpoint for an ECP service.

We will use the `changeItemQuantity` operation, defined in the `orders` API definition, as a real world example.

# Steps

First things first, let's check the Story card created for this task.

![change_item_quantity_story.png](assets/img/change_item_quantity_story.png)

Looks pretty straight-forward, let's get cracking!

## Domain

We start from the Domain layer, with a TDD approach.

Let's add a new method in the `Order` class, located in `orders-domain` module, in the `aggregate` package.
For the moment we will just throw a `NotImplementedException`.

```java
public void changeItemQuantity(OrderItemId orderItemId, BigDecimal quantity)
{
  throw new NotImplementedException();  
}
```

Then open the `OrderTest` class in the test package of the module, and add a test method for this.

```java
  @Test
  public void changeItemQuantity()
  {
    var order = Order.newBuilder()
            .orderId("123")
            .orderState(OrderStateEnum.BASKET)
            .build();

    var item = createDummyOrderItem("n1", BigDecimal.ONE, BigDecimal.ONE);

    assertThrows(NotImplementedException.class, () -> order.changeItemQuantity(item.getId(), BigDecimal.ONE));
  }
```

In this test we are using some utility methods present in the test class to generate the object we need.
Now run the test and check that it passes.

Perfect! Now let's update test and domain implementations to actually perform the operations for changing 
the quantity of the item according to the requirements and ACs defined in the Story.

The first thing we should check is that it's possible to perform an operation on the order, 
so we have to check that it is in a consistent state (not `submitted`).

Then we have to check that the item for which we want to perform the quantity change is actually present in the order.

Finally, we have to check that the quantity we received to update the item is greater than 0.

Already for these validations we notice that we need to define some `Ecp Exceptions` to be thrown if those validations are unsuccessful.

To do so let's have a look at the `orders-text` module in this project.

### Adding texts

To add the messages used by our `Ecp Exception` we will leverage our `Ecp Text Generator Plugin`.

Open the yaml file included in that module, it's called `orders-text.yaml`.
For this Story I added the following texts so far:

```yaml
textMessages:
  orders:
    order-change-item-quantity-other-state: "Impossible to change quantity for OrderItem ${orderItemId} in Order ${orderId}, Order is in state ${state}."
    order-change-item-quantity-item-not-present: "OrderItem with id ${orderItemId} is not present in the Order."
    order-change-item-quantity-less-than-zero: "Cannot change the quantity for OrderItem ${orderItemId} on Order ${orderId}. Quantity is less than 0."
    order-change-item-quantity-not-allowed: "Quantity cannot be changed for OrderItem ${orderItemId}."
```

Let's quickly breakdown what is the meaning of this yaml file.

The first line, `textMessages`, must always be present.

The second line, `orders`, identifies the `group`, under which the messages will be logged for. This information will be present in the exception we throw. 
We can have multiple groups and multiple messages for each group.

Then you will see a list of messages, where the `key` is the `code` of the message, and  the `value` is the actual message (including placeholders).

Once you're comfortable with the text messages you defined, compile the `orders-text` module in order to have access to the new methods.

Everything should run successfully. Now let's get back to the `domain` module.

### Using those exceptions in the Root Aggregate class

First, let's write the tests for checking those exceptions!
**Some will be in OrderTest, some in OrderItemsTest**

```java
  @Test
  public void changeItemQuantityToFinalizedOrder()
  {
    var orderItemId = new OrderItemId("444");

    var order = Order.newBuilder()
        .orderId("123")
        .orderState(OrderStateEnum.COMPLETED)
        .build();

    var item = createDummyOrderItem("n1", BigDecimal.ONE, BigDecimal.valueOf(2));

    assertThrows(EcpException.class, () -> order.changeItemQuantity(orderItemId, BigDecimal.ONE));
  }

  @Test
  public void changeItemQuantityItemNotPresent()
  {
    var orderItemId = new OrderItemId("444");

    var order = Order.newBuilder()
        .orderId("123")
        .orderState(OrderStateEnum.BASKET)
        .build();

    assertThrows(EcpException.class, () -> order.changeItemQuantity(orderItemId, BigDecimal.ONE));
  }

  @Test
  public void changeItemQuantityItemChangeQuantityNotAllowed()
  {
    var itemId = "444";

    var orderItem = OrderItem.newBuilder()
        .orderItemId(itemId)
        .catalogItem(CatalogItem.newBuilder()
            .catalogItemId("1")
            .quantityChangeAllowed(false)
            .build())
        .build();

    var items = new OrderItems();

    items.addOrderItem(orderItem);

    var order = Order.newBuilder()
        .orderId("111")
        .orderState(OrderStateEnum.BASKET)
        .items(items)
        .build();

    assertThrows(EcpException.class, () -> order.changeItemQuantity(orderItem.getId(), BigDecimal.TEN));

  }

  @Test
  public void changeItemQuantityNegativeValue()
  {
    var orderItemId = new OrderItemId("444");

    var order = Order.newBuilder()
        .orderId("123")
        .orderState(OrderStateEnum.BASKET)
        .build();

    var item = createDummyOrderItem("444", BigDecimal.ONE, BigDecimal.valueOf(-10));

    assertThrows(EcpException.class, () -> order.changeItemQuantity(orderItemId, BigDecimal.valueOf(-10)));
  }
```

Now, implement those exceptions in the Root Aggregate!

```java
  public void changeItemQuantity(OrderItem orderItem, String providedOrderItemId, BigDecimal quantity)
  {
    Objects.requireNonNull(orderItemId);
    Objects.requireNonNull(quantity);

    if (isOrderFinalized())
    {
      throw new EcpException(OrdersText.orderChangeItemQuantityOtherState(orderItemId.toString(), getId(), orderState));
    }

    if (quantity.compareTo(BigDecimal.ZERO) <= 0)
    {
      throw new EcpException(OrdersText.orderChangeItemQuantityLessThanZero(orderItemId.toString(), getId()));
    }
    
    // here we will change the quantity
    
    // here we will calculate the totals
    }
```

Perfect! Let's run the tests! We expect all of them to pass.

Now that we handled the exceptions and some of the Story requirements, let's implement the `changeItemQuantity` 
operation on the `OrderItem` Entity. 

### Keeping integrity: perform the operation in the OrderItems entity class

First, we write the test expecting the quantity for the item to be changed after performing the operation.
```java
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

Let's add a method to replace the item in the OrderItems list.

```java
  public void changeItemQuantity(OrderItemId orderItemId, BigDecimal quantity)
  {
    var originalOrderItem = getItemById(orderItemId);

    if (originalOrderItem == null)
    {
      throw new EcpException(OrdersText.orderChangeItemQuantityItemNotPresent(orderItemId.toString()));
    }

    if (!originalOrderItem.getItem().isQuantityChangeAllowed())
    {
      throw new EcpException(OrdersText.orderChangeItemQuantityNotAllowed(orderItemId));
    }

    var updatedItem = OrderItem.newBuilder()
        .orderItemId(orderItemId.toString())
        .unitPrice(originalOrderItem.getUnitPrice())
        .catalogItem(originalOrderItem.getItem())
        .taxes(originalOrderItem.getTaxes())
        .voided(originalOrderItem.isVoided())
        .attributes(originalOrderItem.getAttributes())
        .quantity(quantity)
        .build();

    itemList.stream()
        .filter(i -> i.getId().equals(Objects.requireNonNull(orderItemId)))
        .findFirst()
        .map(i -> itemList.remove(i));

    itemList.add(updatedItem);
  }
```

And update the Root Aggregate to call this method.


### Root Aggregate final form

The `changeItemQuantity` method should look like this now.

```java
  public void changeItemQuantity(OrderItem orderItem, String providedOrderItemId, BigDecimal quantity)
  {
    Objects.requireNonNull(orderItemId);
    Objects.requireNonNull(quantity);

    if (isOrderFinalized())
    {
      throw new EcpException(OrdersText.orderChangeItemQuantityOtherState(orderItemId.toString(), getId(), orderState));
    }

    if (quantity.compareTo(BigDecimal.ZERO) <= 0)
    {
      throw new EcpException(OrdersText.orderChangeItemQuantityLessThanZero(orderItemId.toString(), getId()));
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

Now we should be able to run all the tests and still get a successful execution!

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

We also need to extend the Integration Tests to validate this change quantity endpoint. Let's add an utility method in the test class.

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

And now let's call it from the basic flow test method.

```java
  @Test
  public void basicOrderInteractionIT() throws Exception
  {
    [...]

    var retrievedOrder = getOrder(orderWithItem.getOrderId());

    var orderItemId = retrievedOrder.getItems().get(0).getOrderItemId();

    var orderWithChangedQuantity = changeItemQuantity(retrievedOrder, orderItemId, BigDecimal.valueOf(5));

    [...]
        
  }
```

We have now reached the end of this Story handling: if we run the `mvn clean install` command we now expect the service to build,
the code coverage to be satisfied.