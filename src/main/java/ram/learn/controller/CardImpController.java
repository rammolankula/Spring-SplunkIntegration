package ram.learn.controller;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ram.learn.model.Card;
import ram.learn.service.CardService;



@RestController
@RequestMapping("/card")
public class CardImpController {
    
    // Logger initialization
	Logger logger = LogManager.getLogger(CardImpController.class);
    
    @Autowired
    CardService service;
    
    // Create a new Card
    @PostMapping("/addcard")
    public Card createCard(@RequestBody Card card) {
        logger.info("Add Card API Called:::::::{}", card.getCid()); // Corrected logging
        Card cardAdd = service.addCard(card);
        logger.info("Card added:::{}", card.getCid()); // Corrected logging
        return cardAdd;
    }
    
    // Get all Cards
    @GetMapping("/All")
    public List<Card> getCards(){
        logger.info("Get All Cards Details API called:::"); // Corrected logging
        List<Card> listOfCards = service.getAll();
        logger.info("Get All Cards:::{}", listOfCards); // Corrected logging
        return listOfCards;
    }
    
    // Get a single Card by ID
    @GetMapping("/{id}")
    public Card getOneCard(@PathVariable int id) {
        logger.info("Get One Card API called for ID: {}", id); // Corrected logging
        Card card = service.getOneId(id);
        logger.info("Get Card:::{}", card); // Corrected logging
        return card;
    }
}
