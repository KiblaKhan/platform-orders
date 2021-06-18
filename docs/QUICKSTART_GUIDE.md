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
public void changeItemQuantity(OrderItem orderItem, String providedOrderItemId, BigDecimal quantity)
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

    assertThrows(NotImplementedException.class, () -> order.changeItemQuantity(item, "n1", BigDecimal.ONE));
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
    order-change-item-quantity-item-not-present: "OrderItem ${orderItemId} is not present in the Order ${orderId}."
    order-change-item-quantity-less-than-zero: "Cannot change the quantity for OrderItem ${orderItemId} on Order ${orderId}. Quantity is less than 0."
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

```java
  @Test
  public void changeItemQuantityToFinalizedOrder()
  {
    var order = Order.newBuilder()
        .orderId("123")
        .orderState(OrderStateEnum.COMPLETED)
        .build();
    
    var item = createDummyOrderItem("n1", BigDecimal.ONE, BigDecimal.valueOf(2));
    
    assertThrows(EcpException.class, () -> order.changeItemQuantity(item, "n1", BigDecimal.ONE));
  }

  @Test
  public void changeItemQuantityItemNotPresent()
  {
    var order = Order.newBuilder()
        .orderId("123")
        .orderState(OrderStateEnum.BASKET)
        .build();

    assertThrows(EcpException.class, () -> order.changeItemQuantity(null, "n1", BigDecimal.ONE));
  }

  @Test
  public void changeItemQuantityNegativeValue()
  {
    var order = Order.newBuilder()
        .orderId("123")
        .orderState(OrderStateEnum.BASKET)
        .build();

    var item = createDummyOrderItem("n1", BigDecimal.ONE, BigDecimal.valueOf(-10));

    assertThrows(EcpException.class, () -> order.changeItemQuantity(item, "n1", BigDecimal.valueOf(-10)));
  }
```

Now, implement those exceptions in the Root Aggregate!

```java
  public void changeItemQuantity(OrderItem orderItem, String providedOrderItemId, BigDecimal quantity)
  {
    Objects.requireNonNull(quantity);
    
    if (orderItem == null)
    {
      throw new EcpException(OrdersText.orderChangeItemQuantityItemNotPresent(providedOrderItemId, getId()));
    }
    
    if (isOrderFinalized())
    {
      throw new EcpException(OrdersText.orderChangeItemQuantityOtherState(orderItem.getId(), getId(), orderState));
    }
    
    if (orderItem.getQuantity().compareTo(BigDecimal.ZERO) <= 0)
    {
      throw new EcpException(OrdersText.orderChangeItemQuantityLessThanZero(orderItem.getId(), getId()));
    }
    
    // here we will change the quantity
    
    // here we will calculate the totals
    }
```

Perfect! Let's run the tests! We expect all of them to pass.

Now that we handled the exceptions and requirements of the Story, let's implement the `changeItemQuantity` 
operation on the `OrderItem` Entity. 

### Keeping integrity: perform the operation in the OrderItems entity class

First, we write the test expecting the quantity for the item to be changed after performing the operation.
```java
  @Test
  public void changeItemQuantity()
  {
    var order = Order.newBuilder()
    .orderId("123")
    .orderState(OrderStateEnum.BASKET)
    .build();
    
    var item = createDummyOrderItem("n1", BigDecimal.ONE, BigDecimal.ONE);
    
    order.addOrderItem(item);
    
    assertNotNull(order);
    
    assertEquals(BigDecimal.ONE, order.getItems().getItemById(item.getId()).getQuantity());
    
    item = createDummyOrderItem("n1", BigDecimal.ONE, BigDecimal.valueOf(2));
    
    order.changeItemQuantity(item, item.getId().toString(), BigDecimal.valueOf(2));
    
    assertNotNull(order);
    assertEquals(BigDecimal.valueOf(2), order.getItems().getItemById(item.getId()).getQuantity());
    assertEquals(2, order.getTotals().getItemCount());
  }
```

Let's add a method to replace the item in the OrderItems list.

```java
  public void changeItemQuantity(OrderItem orderItem, BigDecimal quantity)
  {
    var update = OrderItem.newBuilder()
        .orderItemId(orderItem.getId().toString())
        .unitPrice(orderItem.getUnitPrice())
        .catalogItem(orderItem.getItem())
        .taxes(orderItem.getTaxes())
        .voided(orderItem.isVoided())
        .attributes(orderItem.getAttributes())
        .quantity(quantity)
        .build();

    itemList.stream()
        .filter(i -> i.getId().equals(Objects.requireNonNull(orderItem.getId())))
        .findFirst()
        .map(i -> itemList.remove(i));

    itemList.add(update);
  }
```

And update the Root Aggregate to call this method.


### Root Aggregate final form


The `changeItemQuantity` method should look like this now.

```java
  public void changeItemQuantity(OrderItem orderItem, String providedOrderItemId, BigDecimal quantity)
  {
    Objects.requireNonNull(quantity);

    if (orderItem == null)
    {
      throw new EcpException(OrdersText.orderChangeItemQuantityItemNotPresent(providedOrderItemId, getId()));
    }

    if (isOrderFinalized())
    {
      throw new EcpException(OrdersText.orderChangeItemQuantityOtherState(orderItem.getId(), getId(), orderState));
    }

    if (orderItem.getQuantity().compareTo(BigDecimal.ZERO) <= 0)
    {
      throw new EcpException(OrdersText.orderChangeItemQuantityLessThanZero(orderItem.getId(), getId()));
    }

    // TODO: Check validation rule if item quantity can be changed.

    // TODO: shouldn't we also handle UOM? It's not in the ACs, but I think we should change quantity only for items that are countable (i.e. not weighted).

    items.changeItemQuantity(orderItem, quantity);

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

    logger.trace("lookup item from the order");
    var orderItem = order.getItems().getItemById(new OrderItemId(command.getOrderItemId()));

    if (orderItem == null)
    {
      throw new EcpException(OrdersText.orderChangeItemQuantityItemNotPresent(command.getOrderItemId(), command.getOrderId()));
    }

    logger.trace("update item quantity");
    order.changeItemQuantity(orderItem, command.getOrderItemId(), command.getQuantity());

    logger.trace("persist order");
    var persistedOrder = repository.save(order);

    logger.trace("AddItemToOrderCommandHandlerImpl::execute return order response");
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

