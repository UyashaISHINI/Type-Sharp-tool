package model;

public class LinkedListInput {

    private Node head;

    private static class Node {
        char data;
        Node next;
        Node(char data) { this.data = data; }
    }

    public void addChar(char c) {
        Node newNode = new Node(c);
        if (head == null) head = newNode;
        else {
            Node temp = head;
            while (temp.next != null) temp = temp.next;
            temp.next = newNode;
        }
    }

    public String getText() {
        StringBuilder sb = new StringBuilder();
        Node temp = head;
        while (temp != null) {
            sb.append(temp.data);
            temp = temp.next;
        }
        return sb.toString();
    }

    public void clear() { head = null; }
}
