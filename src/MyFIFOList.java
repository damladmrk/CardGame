// MyFIFOList.java

/**
 * Proje kısıtlamalarına uymak için (sadece ArrayList'e izin veriliyor)
 * sıfırdan yazılmış, Card nesneleri için FIFO (kuyruk) davranışı
 * sergileyen basit bir bağlı liste.
 * java.util.LinkedList yerine kullanılır.
 * Ekleme (add) ve çıkarma (pollFirst) O(1) karmaşıklığındadır.
 */
public class MyFIFOList {

    /**
     * Bağlı listenin iç düğüm (node) yapısı.
     */
    class Node {
        Card card;
        Node next;

        Node(Card card) {
            this.card = card;
            this.next = null;
        }
    }

    private Node head; // Listenin başı (çıkarılacak yer)
    private Node tail; // Listenin sonu (eklenecek yer)
    private int size;

    public MyFIFOList() {
        this.head = null;
        this.tail = null;
        this.size = 0;
    }

    /**
     * Kuyruğun boş olup olmadığını kontrol eder.
     * @return true - kuyruk boşsa.
     */
    public boolean isEmpty() {
        return this.size == 0; // veya head == null
    }

    public Node getHeadNode() {
        return this.head;
    }

    /**
     * Kuyruğun sonuna yeni bir kart ekler (FIFO).
     * @param card Eklenecek kart.
     */
    public void add(Card card) {
        Node newNode = new Node(card);
        if (isEmpty()) {
            // Liste boşsa, head ve tail aynı node'u gösterir
            this.head = newNode;
            this.tail = newNode;
        } else {
            // Liste doluysa, son elemanın (tail) next'ine ekle
            this.tail.next = newNode;
            // Yeni tail'i güncelle
            this.tail = newNode;
        }
        this.size++;
    }

    /**
     * Kuyruğun başındaki kartı (ilk ekleneni) kuyruktan çıkarmadan döndürür.
     * @return Kuyruğun başındaki kart, boşsa null.
     */
    public Card peekFirst() {
        if (isEmpty()) {
            return null;
        }
        return this.head.card;
    }

    /**
     * Kuyruğun başındaki kartı (ilk ekleneni) kuyruktan çıkarır ve döndürür.
     * @return Çıkarılan kart, boşsa null.
     */
    public Card pollFirst() {
        if (isEmpty()) {
            return null;
        }

        // Baştaki kartı al
        Card cardToReturn = this.head.card;

        // Head'i bir sonrakine kaydır
        this.head = this.head.next;

        // Eğer head null olduysa (kuyruk boşaldıysa), tail'i de null yap
        if (this.head == null) {
            this.tail = null;
        }

        this.size--;
        return cardToReturn;
    }

    /**
     * Kuyruktaki eleman sayısını döndürür.
     */
    public int size() {
        return this.size;
    }

    // --- Iterator Sorunu İçin ---
    // Eğer 'iterator' gereken yerde basit bir 'foreach' döngüsü
    // kullanmıyorsan, listeyi dolaşmak için bu metodu kullanabilirsin:

    /**
     * Dışarıdan listenin başını almak için.
     * (Iterator yerine manuel dolaşım için)
     */
    /*
    public Node getHeadNode() {
        return this.head;
    }
    */

    // VEYA
    // Eğer iterator'a sadece 'remove(Card card)' işlemi için 
    // ihtiyacın varsa, buraya özel bir 'remove' metodu ekleyebiliriz:

    /**
     * Listeden belirli bir Card nesnesini (referans olarak) kaldırır.
     * Bu, O(N) karmaşıklığındadır (N = bu listedeki kart sayısı).
     * @return true - kart bulundu ve silindiyse.
     */
    public boolean remove(Card card) {
        if (isEmpty()) return false;

        // Durum 1: Head silinecekse
        if (this.head.card == card) {
            pollFirst(); // pollFirst() head/tail ayarını yapar
            return true;
        }

        // Durum 2: Aradaki veya sondaki bir eleman silinecekse
        Node current = this.head;
        while (current.next != null) {
            if (current.next.card == card) {
                Node nodeToRemove = current.next;
                current.next = nodeToRemove.next; // Bağlantıyı atla

                // Eğer silinen node tail ise, tail'i güncelle
                if (nodeToRemove == this.tail) {
                    this.tail = current;
                }

                this.size--;
                return true;
            }
            current = current.next;
        }

        return false; // Bulunamadı
    }
}