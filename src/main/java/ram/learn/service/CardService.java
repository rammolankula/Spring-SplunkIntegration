package ram.learn.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import ram.learn.model.Card;

@Service
public class CardService {
	
	List<Card> cardList=new ArrayList<Card>();
	
	public Card addCard(Card card) {
		
		card.setCardNumber(UUID.randomUUID().toString());
		cardList.add(card);
		return card;	
	}
	
	public List<Card> getAll(){
		List<Card> list=null;
		list=cardList;
		return list;
	}
	
	public Card getOneId(int id) {
		 Card card = cardList
		            .stream()
		            .filter(cardlam -> cardlam.getCid() != null && cardlam.getCid() == id)  // Null check added here
		            .findAny()
		            .orElseThrow(() -> new RuntimeException("Unable to process the request for ID: " + id));
		return card;
	}
	
}
