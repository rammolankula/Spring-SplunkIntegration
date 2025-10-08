# Chapter 3: Service Layer

Welcome back! In our previous chapters, we set up the stage for our card application:
*   In [Chapter 1: REST Controller](01_rest_controller_.md), we learned about the **REST Controller** – our application's "receptionist" or "customer service desk" that handles incoming requests.
*   In [Chapter 2: Card Data Model](02_card_data_model_.md), we defined the **Card Data Model** – the "blueprint" for what a `Card` looks like in our application.

Now, imagine this: A customer comes to the receptionist (our [REST Controller](01_rest_controller_.md)) and asks, "Please create a new card for me." The receptionist takes down the details (like `cardName`, `cardHolderName`). But who actually *processes* this request? Who generates a unique card number, checks if all details are valid, and then stores the card?

This is where the **Service Layer** comes in!

### Why do we need a Service Layer?

Think of our application as a well-organized company building again:
*   The **[REST Controller](01_rest_controller_.md)** is the **receptionist** – they greet customers, listen to requests, and give back answers. Their job is *not* to do the actual work, but to understand the request and pass it to the right specialist.
*   The **[Card Data Model](02_card_data_model_.md)** is the **standard form** used to collect and share customer information.

If the receptionist (controller) tried to do *all* the complex work, they would get overwhelmed, and the front desk would become messy. This is bad for organization and hard to manage.

The **Service Layer** is like the **specialized workforce** or the **expert teams** *behind the scenes*. When the receptionist gets a request like "create a new card," they don't do it themselves. Instead, they hand it over to the "Card Creation Team" (our Service Layer). This team knows *how* to create a card, applies all the necessary rules, and then tells the receptionist, "It's done!"

The main problem the Service Layer solves is **separating concerns**:
*   **Controller's Concern:** Handle web requests, convert input/output (JSON), pass data. (The "what" is requested).
*   **Service's Concern:** Handle business logic, apply rules, coordinate with data storage. (The "how" to fulfill the request).

### What is a Service Layer?

The **Service Layer** is a dedicated part of your application that contains the core **business logic**. It acts as an intermediate layer between the [REST Controller](01_rest_controller_.md) and where the data is actually stored (which we are simplifying with an `ArrayList` for now).

Here's what it does:
1.  **Receives Data:** It gets data (like a `Card` object) from the [REST Controller](01_rest_controller_.md).
2.  **Applies Business Rules:** It implements specific rules. For example, when adding a new card, it might generate a unique card number, validate inputs, or calculate something.
3.  **Orchestrates Interactions:** It knows *how* to perform an operation. This could involve interacting with a database (which we'll keep simple for now), or calling other services.
4.  **Returns Results:** After performing its operations, it returns the result back to the [REST Controller](01_rest_controller_.md).

This separation keeps our [REST Controller](01_rest_controller_.md) clean and focused only on handling web requests, while the Service Layer handles the actual "heavy lifting" of the application's rules and processes.

### Our `CardService`

In our project, the `CardService` class represents our Service Layer. You might have seen it hinted at in the [REST Controller](01_rest_controller_.md) chapter:

```java
// Inside CardImpController.java
// ...
import ram.learn.service.CardService; // We'll learn about Service Layer in Chapter 3

@RestController
@RequestMapping("/card")
public class CardImpController {
    
    @Autowired
    CardService service; // Spring will automatically provide the service object
    // ...
}
```

This `service` object is an instance of our `CardService` class. The `@Autowired` annotation is Spring Boot's way of saying, "Find me a `CardService` and put it here!" We'll learn more about how Spring manages these objects in a later chapter.

Let's look at the basic structure of our `CardService`:

```java
// src/main/java/ram/learn/service/CardService.java
package ram.learn.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID; // Needed for generating unique IDs

import org.springframework.stereotype.Service; // This annotation tells Spring it's a Service

import ram.learn.model.Card; // We work with our Card data model

@Service // This is how Spring knows this class is part of the Service Layer
public class CardService {
	
	// A simple list to temporarily store cards (no database yet!)
	List<Card> cardList = new ArrayList<>();
	
	// Method to add a new card
	public Card addCard(Card card) {
		// Business logic: Generate a unique card number
		card.setCardNumber(UUID.randomUUID().toString()); 
		cardList.add(card); // Store the card in our temporary list
		return card;	// Return the card with its new number
	}
	
	// Method to get all cards
	public List<Card> getAll() {
		// ... logic to return all cards ...
        return cardList;
	}
	
	// Method to get one card by ID
	public Card getOneId(int id) {
		// ... logic to find a specific card ...
        return null; // Placeholder for now
	}
}
```

#### `@Service` Annotation

The `@Service` annotation above the `CardService` class is a special marker for Spring Boot. It tells Spring, "Hey, this class is a 'Service' component. It contains business logic and should be managed by Spring." This allows Spring to automatically find it and inject it into other parts of our application, like our [REST Controller](01_rest_controller_.md), using `@Autowired`.

### How the `CardService` Works (Adding a New Card)

Let's trace how the "create a new card" request flows through our application, focusing on the Service Layer's role.

#### 1. The Request Arrives at the Controller

The [REST Controller](01_rest_controller_.md) receives an HTTP POST request to `/card/addcard` with JSON data representing a new card.
Example JSON input:
```json
{
  "cid": 1,
  "cardName": "Visa",
  "cardHolderName": "John Doe",
  "cvv": "123",
  "cardType": "Credit"
  // Note: cardNumber is missing, the service will generate it
}
```

The controller maps this JSON to a `Card` object using `@RequestBody`:

```java
// Inside CardImpController.java
@PostMapping("/addcard")
public Card createCard(@RequestBody Card card) {
    logger.info("Add Card API Called:::::::{}", card.getCid());
    // The controller delegates the work to the service layer
    Card cardAdd = service.addCard(card); // THIS IS WHERE THE SERVICE IS CALLED!
    logger.info("Card added:::{}", card.getCid());
    return cardAdd; // The controller returns the processed card
}
```

#### 2. The Controller Calls the Service Layer

The line `Card cardAdd = service.addCard(card);` is crucial. The controller is handing over the `Card` object to the `addCard` method in our `CardService`.

#### 3. The Service Layer Does the Actual Work

Now, the `CardService` takes over:

```java
// Inside CardService.java
public class CardService {
    List<Card> cardList = new ArrayList<>(); // Our temporary storage

    public Card addCard(Card card) {
        // Step 1: Apply a business rule - generate a unique card number
        card.setCardNumber(UUID.randomUUID().toString()); // Generates a unique string like "a1b2c3d4-e5f6-..."

        // Step 2: "Store" the card (for now, in a simple list)
        cardList.add(card);

        // Step 3: Return the processed card
        return card;
    }
    // ... other methods ...
}
```

In this `addCard` method:
*   We use `UUID.randomUUID().toString()` to generate a unique card number. This is a perfect example of **business logic** living in the service layer. The [REST Controller](01_rest_controller_.md) doesn't need to know *how* card numbers are generated, just that they *are* generated.
*   `cardList.add(card)` simulates storing the card. For a real application, this would involve interacting with a database or another system. For now, our `cardList` (a simple Java `ArrayList`) acts as our temporary, in-memory storage.

#### 4. The Service Returns to the Controller, and the Controller Returns to the Client

After `addCard` finishes, it returns the `Card` object (now with its newly generated `cardNumber`) back to the [REST Controller](01_rest_controller_.md). The controller then takes this `Card` object, converts it into JSON, and sends it back to the client.

Example JSON output (from the controller, after service processing):
```json
{
  "cid": 1,
  "cardName": "Visa",
  "cardNumber": "a1b2c3d4-e5f6-4789-abcd-1234567890ef", // Generated by the service
  "cardHolderName": "John Doe",
  "cvv": "123",
  "cardType": "Credit"
}
```

### The Flow of a Request (Service Layer in Action)

Let's visualize this whole process with a simplified diagram for creating a card:

```mermaid
sequenceDiagram
    participant Client as Web Browser
    participant Controller as REST Controller
    participant Service as Service Layer

    Client->>Controller: HTTP POST /card/addcard (with JSON Card data)
    Note over Controller: "Got a request to add a card.
    Note over Controller: I'll convert JSON to a Card object."
    Controller->>Service: Call addCard(cardObject)
    Note over Service: "Okay, I need to add this card.
    Note over Service: First, generate a unique card number."
    Service-->>Service: Generate unique card number (e.g., UUID)
    Note over Service: "Now, I'll store the card in my list."
    Service-->>Service: Add card to cardList
    Service-->>Controller: Return processed Card object
    Note over Controller: "Card added! I'll convert the Card object to JSON."
    Controller-->>Client: HTTP 200 OK (with JSON of the new card)
```

### Other Methods in `CardService`

Our `CardService` also handles getting cards:

#### Getting All Cards (`getAll`)

```java
// Inside CardService.java
public List<Card> getAll() {
    // This method simply returns our list of cards
    // In a real application, this would fetch from a database.
    return cardList;
}
```
When the [REST Controller](01_rest_controller_.md)'s `getCards()` method (which handles `GET /card/All`) calls `service.getAll()`, the Service Layer just returns the current contents of our `cardList`.

#### Getting One Card by ID (`getOneId`)

```java
// Inside CardService.java
public Card getOneId(int id) {
    // This is more complex business logic:
    // We look through our 'cardList' to find a card with a matching 'cid'.
    Card card = cardList
                .stream() // Start looking through the list
                .filter(cardItem -> cardItem.getCid() != null && cardItem.getCid() == id) // Find the one whose ID matches
                .findAny() // Take the first one found
                .orElseThrow(() -> new RuntimeException("Card not found for ID: " + id)); // If not found, throw an error
    return card; // Return the found card
}
```
This `getOneId` method demonstrates how the Service Layer can contain more intricate logic. It iterates through our `cardList`, finds the card with the requested ID, and returns it. If no card is found, it throws an error. This kind of data retrieval and validation is a core responsibility of the Service Layer.

### Service Layer Responsibilities vs. Controller Responsibilities

Let's put it in a simple table:

| Feature             | [REST Controller](01_rest_controller_.md) (Receptionist)        | Service Layer (Specialized Workforce)                                      |
| :------------------ | :-------------------------------------------------------------- | :------------------------------------------------------------------------- |
| **Primary Role**    | Handle incoming web requests, send responses                      | Implement core business logic, orchestrate operations                      |
| **Input/Output**    | Converts JSON to Java objects, Java objects to JSON             | Works with Java objects (e.g., `Card` objects)                             |
| **Logic Type**      | Request mapping, basic input validation (sometimes)             | Complex business rules, data validation, calculations, data storage calls  |
| **Dependency On**   | Service Layer                                                   | Data storage (e.g., `cardList`, or later a database), other services       |
| **Error Handling**  | Catches service errors, formats them for client                 | Throws specific errors related to business rule violations or data issues  |

### Conclusion

In this chapter, we've unlocked the power of the **Service Layer**! We learned that it's the dedicated home for our application's core business logic, keeping our [REST Controller](01_rest_controller_.md) clean and focused on web concerns. We saw how the `CardService` generates unique card numbers and handles finding cards, acting as the "specialized workforce" behind the scenes. This clear separation of responsibilities is a cornerstone of well-designed applications.

Next, we'll look at how our entire Spring Boot application actually starts up and runs. Get ready for the **Spring Boot Application Entry Point**!

[Next Chapter: Spring Boot Application Entry Point](04_spring_boot_application_entry_point_.md)

---
