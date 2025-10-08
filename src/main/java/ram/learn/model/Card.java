package ram.learn.model;

public class Card {

	private Integer cid;
	private String cardName;
	private String cardNumber;
	private String cvv;
	private String cardHolderName;
	private String cardType;

	@Override
	public String toString() {
		return "Card [cid=" + cid + ", cardName=" + cardName + ", cardNumber=" + cardNumber + ", cvv=" + cvv
				+ ", cardHolderName=" + cardHolderName + ", cardType=" + cardType + "]";
	}

	public Integer getCid() {
		return cid;
	}

	public void setCid(Integer cid) {
		this.cid = cid;
	}

	public String getCardName() {
		return cardName;
	}

	public void setCardName(String cardName) {
		this.cardName = cardName;
	}

	public String getCardNumber() {
		return cardNumber;
	}

	public void setCardNumber(String cardNumber) {
		this.cardNumber = cardNumber;
	}

	public String getCvv() {
		return cvv;
	}

	public void setCvv(String cvv) {
		this.cvv = cvv;
	}

	public String getCardHolderName() {
		return cardHolderName;
	}

	public void setCardHolderName(String cardHolderName) {
		this.cardHolderName = cardHolderName;
	}

	public String getCardType() {
		return cardType;
	}

	public void setCardType(String cardType) {
		this.cardType = cardType;
	}

}
