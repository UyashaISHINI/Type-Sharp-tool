package model;

public class LinkedListInput {
    private CharNode head, tail;

    //added char uing linkedList
    public void addChar(char c) {
        CharNode newNode = new CharNode(c);
        if (head == null) head = tail = newNode;
        else {
            tail.next = newNode;
            tail = newNode;
        }
    }

    public String getText() {
        StringBuilder sb = new StringBuilder();
        CharNode current = head;
        while (current != null) {
            sb.append(current.data);
            current = current.next;
        }
        return sb.toString();
    }

    public void clear() {
        head = tail = null;
    }
}
