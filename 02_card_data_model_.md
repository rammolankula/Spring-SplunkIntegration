# Chapter 2: Card Data Model

Welcome back! In [Chapter 1: REST Controller](01_rest_controller_.md), we learned how our application acts like a "receptionist" to receive requests from the outside world. We saw how it accepts JSON data for new cards and sends back JSON data when asked for card details.

But what *is* this "Card" data that the receptionist is talking about? How does our Java application understand what a "Card" is, and what information it contains? That's exactly what we'll explore in this chapter: the **Card Data Model**.

### Why do we need a Card Data Model?

Imagine you're filling out a form to get a new library card. The form has specific spaces for your Name, Address, Phone Number, etc. It wouldn't just be a blank piece of paper; it has a clear structure.

In programming, when our [REST Controller](01_rest_controller_.md) receives information like this JSON:

```json
{
  "cid": 3,
  "cname": "Amex",
  "cnumber": 1122334455667788
}
```

...or when it needs to send out information *about* a card, it needs a clear way to represent that card's details *inside* our Java application. It needs a blueprint or a "form" for a `Card`.

This is where the **Card Data Model** comes in! It defines the structure and attributes (like `cid`, `cardName`, `cardNumber`) that *every* card in our application will have.

### What is a Card Data Model?

At its heart, a **Card Data Model** is just a simple Java object. In the programming world, we often call these **POJOs**, which stands for **Plain Old Java Objects**. Don't let the fancy name scare you – it just means it's a regular Java class that doesn't rely on any complex frameworks or special rules to exist.

Think of it like this:

*   **Blueprint:** It's the design or template for what a "Card" should look like.
*   **Container:** It's a container that holds all the related pieces of information (attributes) about a single card.
*   **Consistent Structure:** It ensures that everywhere in our application, when we talk about a "Card," we're always referring to the same set of properties (like its ID, name, number, etc.).

### Our `Card` Class: The Blueprint in Action

Let's look at the actual Java code that defines our `Card` data model. This is the blueprint for all card-related information in our application.

Here's a simplified view of the `Card` class:

```java
package ram.learn.model; // Where our Card blueprint lives

public class Card {

	// These are the "attributes" or "properties" of a Card
	private Integer cid;         // Card ID
	private String cardName;     // e.g., "Visa", "MasterCard"
	private String cardNumber;   // The actual card number
	private String cvv;          // Security code
	private String cardHolderName; // Name on the card
	private String cardType;     // e.g., "Credit", "Debit"

	// ... We will have special methods here to get and set these values ...

	// ... And a special method for easy printing ...
}
```

Let's break down the important parts:

#### 1. Attributes (Data Fields)

```java
private Integer cid;
private String cardName;
private String cardNumber;
private String cvv;
private String cardHolderName;
private String cardType;
```

*   **`private`**: This keyword is important! It means these attributes (like `cid` or `cardName`) can only be directly accessed from *inside* the `Card` class itself. This is good practice because it keeps the data safe and ensures that other parts of the application interact with the card data in a controlled way.
*   **`Integer cid`**: This is a variable that will hold the unique ID for each card. We use `Integer` (a whole number) for IDs.
*   **`String cardName`**: This holds the brand name of the card (e.g., "Visa"). `String` is used for text.
*   The other attributes (`cardNumber`, `cvv`, `cardHolderName`, `cardType`) are similar, each holding a specific piece of information about the card as a `String`.

These attributes are the "fields" on our "Card" form.

#### 2. Getter Methods (Reading Data)

Since our attributes are `private`, how do other parts of our application read a card's ID or its name? We use **getter methods**!

```java
public Integer getCid() {
    return cid;
}

public String getCardName() {
    return cardName;
}

// ... other getter methods for cardNumber, cvv, etc.
```

*   **`public`**: This means these methods *can* be called from outside the `Card` class.
*   **`Integer getCid()`**: This method's job is simply to `return` the value of the `cid` attribute. If you have a `Card` object, you can call `myCard.getCid()` to find out its ID.
*   Similarly, `getCardName()` returns the `cardName`, and so on for all other attributes.

Think of getter methods as tiny windows into our `Card` object, allowing you to peek at its values without directly touching the `private` attributes.

#### 3. Setter Methods (Changing Data)

What if we want to change a card's name, or set its ID when we first create it? We use **setter methods**!

```java
public void setCid(Integer cid) {
    this.cid = cid;
}

public void setCardName(String cardName) {
    this.cardName = cardName;
}

// ... other setter methods for cardNumber, cvv, etc.
```

*   **`public`**: Again, these methods can be called from outside the `Card` class.
*   **`void`**: This means the method doesn't return any value after it finishes its job.
*   **`setCid(Integer cid)`**: This method takes an `Integer` value (which we're calling `cid` here) and assigns it to the `private` `cid` attribute of *this* `Card` object. The `this.` is used to make sure we're talking about the object's own `cid`.
*   Similarly, `setCardName()` changes the `cardName`, and so on.

Setter methods are like controlled doors that allow you to modify the values inside our `Card` object.

#### 4. `toString()` Method (Easy Printing)

There's one more useful method:

```java
@Override
public String toString() {
    return "Card [cid=" + cid + ", cardName=" + cardName + ", cardNumber=" + cardNumber + ", cvv=" + cvv
            + ", cardHolderName=" + cardHolderName + ", cardType=" + cardType + "]";
}
```

*   The `toString()` method is a special Java method that provides a text representation of an object.
*   When you try to print a `Card` object (like `System.out.println(myCard);` or when our logger uses `logger.info("Card added:::{}", card.getCid());` as seen in [Chapter 1: REST Controller](01_rest_controller_.md)), Java will automatically call this `toString()` method.
*   Our version creates a nice, readable string that shows all the card's attributes. This is super helpful for debugging!

### How the `Card` Data Model Works with the [REST Controller](01_rest_controller_.md)

Let's revisit our "receptionist" analogy. The [REST Controller](01_rest_controller_.md) (our receptionist) uses the `Card` data model to understand what kind of information it's receiving and sending.

```mermaid
sequenceDiagram
    participant Client as Web Browser / App
    participant Spring as Spring Framework
    participant Controller as REST Controller
    participant CardModel as Card Data Model (POJO)
    participant Service as Service Layer

    Client->>Spring: Send JSON data for a new Card (HTTP POST)
    Note over Client: e.g., {"cid": 4, "cardName": "Discover"}
    Spring->>CardModel: "Hey, make a Card object from this JSON."
    Note over Spring: Uses Card's setters (e.g., setCid(4))
    CardModel-->>Spring: Returns a Card object
    Spring->>Controller: Gives the Card object (`@RequestBody Card card`)
    Controller->>Service: Pass the Card object (`service.addCard(card)`)
    Note over Controller: The Controller works with the Card object
    Service-->>Controller: Returns the processed Card object
    Controller->>Spring: Return the Card object
    Spring->>CardModel: "Hey, convert this Card object into JSON."
    Note over Spring: Uses Card's getters (e.g., getCid())
    CardModel-->>Spring: Returns JSON data
    Spring->>Client: Send JSON data back (HTTP 200 OK)
    Note over Client: e.g., {"cid": 4, "cardName": "Discover"}
```

As you can see in the diagram, the `Card` data model acts as the common language or structure that allows different parts of our application (and even Spring Boot itself) to understand and exchange card-related information seamlessly.

### The Full `Card.java` Code

Here is the complete code for our `Card` data model, located in `src/main/java/ram/learn/model/Card.java`:

```java
// src/main/java/ram/learn/model/Card.java
package ram.learn.model;

public class Card {

	// 1. Attributes (private variables to hold data)
	private Integer cid;
	private String cardName;
	private String cardNumber;
	private String cvv;
	private String cardHolderName;
	private String cardType;

	// 2. toString() method (for easy printing and logging)
	@Override
	public String toString() {
		return "Card [cid=" + cid + ", cardName=" + cardName + ", cardNumber=" + cardNumber + ", cvv=" + cvv
				+ ", cardHolderName=" + cardHolderName + ", cardType=" + cardType + "]";
	}

	// 3. Getter and Setter methods for cid
	public Integer getCid() {
		return cid;
	}

	public void setCid(Integer cid) {
		this.cid = cid;
	}

	// 4. Getter and Setter methods for cardName
	public String getCardName() {
		return cardName;
	}

	public void setCardName(String cardName) {
		this.cardName = cardName;
	}

	// 5. Getter and Setter methods for cardNumber
	public String getCardNumber() {
		return cardNumber;
	}

	public void setCardNumber(String cardNumber) {
		this.cardNumber = cardNumber;
	}

	// 6. Getter and Setter methods for cvv
	public String getCvv() {
		return cvv;
	}

	public void setCvv(String cvv) {
		this.cvv = cvv;
	}

	// 7. Getter and Setter methods for cardHolderName
	public String getCardHolderName() {
		return cardHolderName;
	}

	public void setCardHolderName(String cardHolderName) {
		this.cardHolderName = cardHolderName;
	}

	// 8. Getter and Setter methods for cardType
	public String getCardType() {
		return cardType;
	}

	public void setCardType(String cardType) {
		this.cardType = cardType;
	}
}
```

This simple `Card` class is fundamental to our application. It provides a robust and consistent way to represent card information, making it easy for different parts of our code to interact with card data without confusion.

### Conclusion

In this chapter, we've explored the **Card Data Model**, which is a simple Java object (a POJO) that acts as the blueprint for all "Card" entities in our application. We learned about its attributes (like `cid`, `cardName`), how getter methods allow us to read its data, and how setter methods allow us to change its data. This model is crucial for maintaining a consistent understanding of "Card" information throughout our `Spring-SplunkIntegration` project.

Now that we know what a "Card" looks like, how does our application actually *do things* with these cards, like adding them or finding them? That's where the **Service Layer** comes in!

[Next Chapter: Service Layer](03_service_layer_.md)

---
