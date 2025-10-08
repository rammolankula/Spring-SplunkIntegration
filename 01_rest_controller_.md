# Chapter 1: REST Controller

Welcome to the first chapter of our `Spring-SplunkIntegration` tutorial! In this chapter, we're going to explore the very first piece of our application that "talks" to the outside world: the **REST Controller**.

### Why do we need a REST Controller?

Imagine you have a great application running, but how do people or other computer programs actually use it? How do they ask for information or send new data to your application? This is where the **REST Controller** comes in!

Think of your application as a big, organized building. The REST Controller is like the **customer service desk** or the **receptionist**. When someone wants to interact with your building (your application), they don't just walk straight into the back offices. Instead, they go to the customer service desk.

Here, they:
1.  **Tell the receptionist what they want:** "I need a list of all products," or "I want to add a new customer."
2.  **The receptionist understands the request:** They might ask for more details.
3.  **The receptionist then directs the request to the right department:** "Okay, for products, I'll talk to the 'Product Management' team."
4.  **The receptionist gets the answer/result from the department.**
5.  **The receptionist gives the answer back to the person** in an easy-to-understand format.

In our `Spring-SplunkIntegration` project, our application manages "Cards." A typical use case would be: **"How can a web browser or another application ask our system for a list of all cards?"** The REST Controller is how we'll solve this!

### What is a REST Controller?

Let's break down the term:

*   **Controller:** In software, a "controller" is a part of the application that handles incoming requests. It's the central point that receives messages and decides what to do next.
*   **REST:** This stands for **RE**presentational **S**tate **T**ransfer. It's a popular way to design web services where you interact with resources (like "cards") using standard HTTP methods (like GET, POST, PUT, DELETE). It's all about making web applications easy to use and understand for other applications.

So, a **REST Controller** is a special kind of controller that uses the REST principles to handle incoming requests from external systems, like your web browser or another application. It listens for specific web addresses (URLs) and HTTP methods, then processes them, and sends back structured responses, usually in a format called JSON.

### Our CardImpController

In our project, the `CardImpController` is our REST Controller. Let's look at its structure:

```java
package ram.learn.controller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ram.learn.model.Card; // We'll learn about Card in Chapter 2
import ram.learn.service.CardService; // We'll learn about Service Layer in Chapter 3

@RestController
@RequestMapping("/card")
public class CardImpController {
    
    // Logger to track events (details in Chapter 5)
	Logger logger = LogManager.getLogger(CardImpController.class);
    
    // Spring will automatically provide the service object (details in Chapter 3)
    @Autowired
    CardService service;

    // ... methods to handle requests will go here ...
}
```

This code snippet shows the basic setup of our `CardImpController`. Don't worry about the `import` statements for now; they just bring in tools we need. We'll explore `Card` in [Chapter 2: Card Data Model](02_card_data_model_.md) and `CardService` in [Chapter 3: Service Layer](03_service_layer_.md). Also, we'll dive deeper into `Logger` in [Chapter 5: Log4j2 and Splunk HEC Integration](05_log4j2_and_splunk_hec_integration_.md).

For now, let's focus on the key parts that make this a REST Controller:

#### `@RestController`

```java
@RestController
@RequestMapping("/card")
public class CardImpController {
    // ...
}
```

The `@RestController` annotation is like a big sign on our class that tells Spring Boot, "Hey, this class is a REST Controller! It's going to handle web requests and return data directly, usually as JSON."

#### `@RequestMapping("/card")`

```java
@RestController
@RequestMapping("/card") // All methods in this controller will start with /card
public class CardImpController {
    // ...
}
```

The `@RequestMapping("/card")` annotation sets the "base address" for all the things this controller can do. It means that any request to this controller will start with `/card` in the URL. So, if you want to get card information, your URL will typically look something like `http://your-app-address/card/...`.

### Handling Different Kinds of Requests (HTTP Methods)

The `CardImpController` has different "methods" (pieces of code) that handle specific types of requests. These methods are identified by annotations like `@GetMapping` and `@PostMapping`.

#### 1. Getting All Cards (`@GetMapping`)

Let's address our initial use case: **"How can we get a list of all cards?"**

```java
// Get all Cards
@GetMapping("/All") // This method handles GET requests to /card/All
public List<Card> getCards(){
    logger.info("Get All Cards Details API called:::");
    List<Card> listOfCards = service.getAll(); // Asks the service layer for all cards
    logger.info("Get All Cards:::{}", listOfCards);
    return listOfCards; // Returns the list of cards
}
```

*   **`@GetMapping("/All")`**: This annotation tells Spring, "If someone sends an HTTP GET request to `/card/All` (remember our `@RequestMapping("/card")`), then run this `getCards()` method."
    *   **GET requests** are typically used when you want to **retrieve** data from the server without making any changes.
*   **`List<Card> getCards()`**: This is the method that actually does the work. It calls `service.getAll()` to fetch all cards.
*   **`return listOfCards;`**: Whatever Java object this method returns (in this case, a `List` of `Card` objects), Spring Boot automatically converts it into **JSON format** and sends it back to the client.

**Example Interaction:**

Imagine you open your web browser and type: `http://localhost:8080/card/All` (assuming your application is running on `localhost:8080`).

```mermaid
sequenceDiagram
    participant Client as Web Browser
    participant Controller as REST Controller
    participant Service as Service Layer

    Client->>Controller: HTTP GET /card/All
    Note over Controller: "Okay, I got a GET request for /card/All.
    Note over Controller: I'll run the `getCards()` method."
    Controller->>Service: Ask for all cards (`service.getAll()`)
    Service-->>Controller: Here are all the cards!
    Note over Controller: "Got the cards. Now I'll turn them into JSON."
    Controller-->>Client: HTTP 200 OK (with JSON list of cards)
```

The output you'd see in your browser (or another application) would look something like this (in JSON format):

```json
[
  {
    "cid": 1,
    "cname": "Visa",
    "cnumber": 1234567890123456
  },
  {
    "cid": 2,
    "cname": "MasterCard",
    "cnumber": 9876543210987654
  }
]
```
(We will learn what a `Card` object is in [Chapter 2: Card Data Model](02_card_data_model_.md)).

#### 2. Creating a New Card (`@PostMapping` and `@RequestBody`)

Now, what if we want to **send new data** to our application, like creating a new card?

```java
// Create a new Card
@PostMapping("/addcard") // This method handles POST requests to /card/addcard
public Card createCard(@RequestBody Card card) {
    logger.info("Add Card API Called:::::::{}", card.getCid());
    Card cardAdd = service.addCard(card); // Asks the service layer to add the card
    logger.info("Card added:::{}", card.getCid());
    return cardAdd; // Returns the added card
}
```

*   **`@PostMapping("/addcard")`**: This tells Spring to run the `createCard()` method when an HTTP POST request is sent to `/card/addcard`.
    *   **POST requests** are typically used to **send new data** to the server to create a new resource.
*   **`@RequestBody Card card`**: This is a very important part! When you send a POST request, you usually include data in the "body" of the request (like a message attached to a letter). The `@RequestBody` annotation tells Spring, "Take the JSON data from the request body, convert it into a `Card` Java object, and give it to me as the `card` parameter."
*   **`return cardAdd;`**: Similar to `getCards()`, this method returns the `Card` object that was just added, which Spring converts back to JSON for the client.

**Example Interaction:**

Let's say another application sends a POST request to `http://localhost:8080/card/addcard` with the following JSON in its request body:

```json
{
  "cid": 3,
  "cname": "Amex",
  "cnumber": 1122334455667788
}
```

The output returned by our controller would be the same `Card` object, but now confirming it was processed:

```json
{
  "cid": 3,
  "cname": "Amex",
  "cnumber": 1122334455667788
}
```

#### 3. Getting One Card by ID (`@GetMapping` and `@PathVariable`)

What if we want a specific card, not all of them? We can ask for it by its unique ID.

```java
// Get a single Card by ID
@GetMapping("/{id}") // This method handles GET requests like /card/1 or /card/2
public Card getOneCard(@PathVariable int id) {
    logger.info("Get One Card API called for ID: {}", id);
    Card card = service.getOneId(id); // Asks the service layer for a specific card
    logger.info("Get Card:::{}", card);
    return card; // Returns the found card
}
```

*   **`@GetMapping("/{id}")`**: This is a clever one! The curly braces `{}` mean that whatever value is in that part of the URL will be captured. So, if you request `/card/1`, the `1` will be captured. If you request `/card/100`, `100` will be captured.
*   **`@PathVariable int id`**: This annotation works with `@GetMapping("/{id}")`. It tells Spring, "Take the value captured from the URL (the `{id}` part), convert it to an `int` (an integer number), and give it to me as the `id` parameter."
*   **`return card;`**: Returns the `Card` object found with that specific ID.

**Example Interaction:**

If you go to `http://localhost:8080/card/1` in your browser:

The output would be the JSON representation of the card with `cid=1`:

```json
{
  "cid": 1,
  "cname": "Visa",
  "cnumber": 1234567890123456
}
```

### Summary of How the REST Controller Works

1.  **Incoming Request:** A client (like a web browser) sends an HTTP request to a specific URL (e.g., `GET /card/All`).
2.  **Spring Boot Magic:** Spring Boot receives this request and, thanks to the `@RestController` and `@RequestMapping` annotations, knows to send it to our `CardImpController`.
3.  **Method Mapping:** Spring Boot then looks at the specific HTTP method (`GET`, `POST`) and the path (`/All`, `/addcard`, `/{id}`) to figure out which method in our `CardImpController` should handle it.
4.  **Input Processing:** If the request needs data (like for `@PostMapping` with `@RequestBody` or `@GetMapping` with `@PathVariable`), Spring Boot helps extract and convert that data into Java objects.
5.  **Delegation to Service Layer:** The controller's method then calls the appropriate method in the `service` object (our `CardService`). This is like the receptionist handing the request over to the right department. We'll explore the [Service Layer](03_service_layer_.md) in the next chapter.
6.  **Response Generation:** Once the service layer returns data, the controller receives it. Spring Boot then takes this Java object and converts it into a standard format, usually **JSON**, and sends it back to the client as the response.

### Conclusion

In this chapter, we've learned that the **REST Controller** is the front-facing part of our application. It's like the customer service desk that handles all incoming requests from the outside world. We saw how annotations like `@RestController`, `@RequestMapping`, `@GetMapping`, `@PostMapping`, `@RequestBody`, and `@PathVariable` help us define which URLs and HTTP methods trigger specific actions in our application and how our application returns data, typically in JSON format.

Next, we'll dive into the actual data that these controllers work with. Get ready to learn about the **Card Data Model**!

[Next Chapter: Card Data Model](02_card_data_model_.md)

---

<sub><sup>Generated by [AI Codebase Knowledge Builder](https://github.com/The-Pocket/Tutorial-Codebase-Knowledge).</sup></sub> <sub><sup>**References**: [[1]](https://github.com/rammolankula/Spring-SplunkIntegration/blob/adff42aebae92763c2f0f6a4d55e4008b2399960/src/main/java/ram/learn/controller/CardImpController.java)</sup></sub>
