package project20280.list;

import project20280.interfaces.List;

import java.util.Iterator;

public class CircularlyLinkedList<E> implements List<E> {

    private class Node<T> {
        private T data;
        private Node<T> next;

        public Node(T e, Node<T> n) {
            data = e;
            next = n;
        }

        public T getData() {
            return data;
        }

        public void setNext(Node<T> n) {
            next = n;
        }

        public Node<T> getNext() {
            return next;
        }
    }

    private Node<E> tail = null;
    private int size = 0;

    public CircularlyLinkedList() {

    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public E get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index out of bounds: " + index);
        }
        Node<E> current = tail;
        for (int i = 0; i <= index; i++) {
            current = current.next;
        }
        return current.data;
    }

    @Override
public void add(int index, E e) {
    if (index < 0 || index > size) {
        throw new IndexOutOfBoundsException("Index out of bounds: " + index);
    }
    if (isEmpty()) {
        addFirst(e);
    } else if (index == size) {
        addLast(e);
    } else {
        Node<E> current = tail;
        for (int i = 0; i < index; i++) {
            current = current.getNext();
        }
        Node<E> newNode = new Node<>(e, current.getNext());
        current.setNext(newNode);
        size++;
    }
}


    @Override
    public E remove(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index out of bounds: " + index);
        }
        if (index == 0) {
            return removeFirst();
        }
        Node<E> current = tail;
        for (int i = 0; i < index; i++) {
            current = current.next;
        }
        Node<E> removedNode = current.next;
        current.next = removedNode.next;
        size--;
        return removedNode.data;
    }

    public void rotate() {
        if (!isEmpty()) {
            tail = tail.next;
        }
    }

    private class CircularlyLinkedListIterator<E> implements Iterator<E> {
        Node<E> curr = (Node<E>) tail;

        @Override
        public boolean hasNext() {
            return curr != null && (curr.next != tail);
        }

        @Override
        public E next() {
            E res = curr.data;
            curr = curr.next;
            return res;
        }
    }

    @Override
    public Iterator<E> iterator() {
        return new CircularlyLinkedListIterator<E>();
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public E removeFirst() {
        if (isEmpty()) {
            return null;
        }
        Node<E> removedNode = tail.next;
        if (size == 1) {
            tail = null;
        } else {
            tail.next = removedNode.next;
        }
        size--;
        return removedNode.data;
    }

    @Override
    public E removeLast() {
        if (isEmpty()) {
            return null;
        }
        Node<E> current = tail;
        for (int i = 0; i < size - 1; i++) {
            current = current.next;
        }
        Node<E> removedNode = tail;
        if (size == 1) {
            tail = null;
        } else {
            current.next = tail.next;
            tail = current;
        }
        size--;
        return removedNode.data;
    }

    @Override
    public void addFirst(E e) {
        if (isEmpty()) {
            tail = new Node<>(e, null);
            tail.next = tail;
        } else {
            Node<E> newNode = new Node<>(e, tail.next);
            tail.next = newNode;
        }
        size++;
    }

    @Override
    public void addLast(E e) {
        addFirst(e);
        tail = tail.next;
    }

    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        Node<E> curr = tail;
        if (tail != null) {
            do {
                curr = curr.next;
                sb.append(curr.data);
                if (curr.next != tail.next) {
                    sb.append(", ");
                }
            } while (curr != tail);
        }
        sb.append("]");
        return sb.toString();
    }

    public static void main(String[] args) {
        CircularlyLinkedList<Integer> ll = new CircularlyLinkedList<Integer>();
        for (int i = 10; i < 20; ++i) {
            ll.addLast(i);
        }

        System.out.println(ll);

        ll.removeFirst();
        System.out.println(ll);

        ll.removeLast();
        System.out.println(ll);

        ll.rotate();
        System.out.println(ll);

        ll.removeFirst();
        ll.rotate();
        System.out.println(ll);

        ll.removeLast();
        ll.rotate();
        System.out.println(ll);

        for (Integer e : ll) {
            System.out.println("value: " + e);
        }
    }
}
