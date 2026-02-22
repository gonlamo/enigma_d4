package ejercicio1;

public class Customer {

    private String name;
    private Address address;
    private int membershipLevel;

    public Customer(String name, Address address, int membershipLevel) {
        this.name = name;
        this.address = address;
        this.membershipLevel = membershipLevel;
    }

    public String getName() {
        return name;
    }

    public Address getAddress() {
        return address;
    }

    public int getMembershipLevel() {
        return membershipLevel;
    }

    public boolean hasMemberDiscount() {
        return membershipLevel == 1;
    }
}
