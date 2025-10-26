
public class HealthTree {
    public HealthNode rootHealthNode;

    // --- AVL Yardımcı Fonksiyonlar ---
    private int getHeight(HealthNode node) {
        return (node == null) ? 0 : node.height;
    }

    private void updateHeight(HealthNode node) {
        if (node != null) {
            node.height = 1 + Math.max(getHeight(node.leftHealthNode), getHeight(node.rightHealthNode));
        }
    }

    private int getBalanceFactor(HealthNode node) {
        if (node == null) return 0;
        return getHeight(node.leftHealthNode) - getHeight(node.rightHealthNode);
    }

    private HealthNode rotateRight(HealthNode y) {
        HealthNode x = y.leftHealthNode;
        HealthNode temp = x.rightHealthNode;

        // Rotasyon
        x.rightHealthNode = y;
        y.leftHealthNode = temp;

        // Yükseklik güncelle
        updateHeight(y);
        updateHeight(x);

        return x;
    }

    private HealthNode rotateLeft(HealthNode x) {
        HealthNode y = x.rightHealthNode;
        HealthNode temp = y.leftHealthNode;

        // Rotasyon
        y.leftHealthNode = x;
        x.rightHealthNode = temp;

        // Yükseklik güncelle
        updateHeight(x);
        updateHeight(y);

        return y;
    }

    // --- EKLEME ---
    public void insertHealthNode(Card card) {
        rootHealthNode = insertHealthNodeRec(rootHealthNode, card.healthCurrentValue, card);
    }

    private HealthNode insertHealthNodeRec(HealthNode node, int healthKey, Card card) {
        if (node == null)
            return new HealthNode(healthKey, card);

        if (healthKey < node.healthKey)
            node.leftHealthNode = insertHealthNodeRec(node.leftHealthNode, healthKey, card);
        else if (healthKey > node.healthKey)
            node.rightHealthNode = insertHealthNodeRec(node.rightHealthNode, healthKey, card);
        else {
            // Aynı healthKey → listeye ekle (giriş sırasını koruyarak)
            node.cardList.add(card);
            return node;
        }

        updateHeight(node);
        int balance = getBalanceFactor(node);

        // AVL dengesizlikleri
        if (balance > 1 && healthKey < node.leftHealthNode.healthKey)
            return rotateRight(node);
        if (balance < -1 && healthKey > node.rightHealthNode.healthKey)
            return rotateLeft(node);
        if (balance > 1 && healthKey > node.leftHealthNode.healthKey) {
            node.leftHealthNode = rotateLeft(node.leftHealthNode);
            return rotateRight(node);
        }
        if (balance < -1 && healthKey < node.rightHealthNode.healthKey) {
            node.rightHealthNode = rotateRight(node.rightHealthNode);
            return rotateLeft(node);
        }

        return node;
    }

    // --- SİLME ---
    public void removeHealthNode(Card card) {
        rootHealthNode = removeHealthNodeRec(rootHealthNode, card, card.healthCurrentValue);
    }

    // HealthTree.java içine ekle
    public HealthNode findExactHealthNode(HealthNode node, int key) {
        while (node != null) {
            if (key < node.healthKey) node = node.leftHealthNode;
            else if (key > node.healthKey) node = node.rightHealthNode;
            else return node; // eşleşti
        }
        return null;
    }

    public HealthNode removeHealthNodeRec(HealthNode node, Card card, int healthKey) {
        if (node == null) return null;

        if (healthKey < node.healthKey)
            node.leftHealthNode = removeHealthNodeRec(node.leftHealthNode, card, healthKey);
        else if (healthKey > node.healthKey)
            node.rightHealthNode = removeHealthNodeRec(node.rightHealthNode, card, healthKey);
        else {
            // Aynı healthKey node bulundu → listedeki kartı kaldır
            if (node.cardList != null) {
                // Bu 'remove', bir önceki adımda yazdığımız MyFIFOList
                // sınıfının içindeki O(N) 'remove' metodudur.
                node.cardList.remove(card);
            }


            // Eğer liste boşsa → node sil
            if (node.cardList.isEmpty()) {
                if (node.leftHealthNode == null) return node.rightHealthNode;
                else if (node.rightHealthNode == null) return node.leftHealthNode;
                else {
                    HealthNode successor = findMinHealthNode(node.rightHealthNode);
                    node.healthKey = successor.healthKey;
                    node.cardList = successor.cardList;
                    node.rightHealthNode = deleteMinHealthNode(node.rightHealthNode);
                }
            }
        }

        updateHeight(node);
        int balance = getBalanceFactor(node);

        // AVL dengeleme
        if (balance > 1 && getBalanceFactor(node.leftHealthNode) >= 0)
            return rotateRight(node);
        if (balance > 1 && getBalanceFactor(node.leftHealthNode) < 0) {
            node.leftHealthNode = rotateLeft(node.leftHealthNode);
            return rotateRight(node);
        }
        if (balance < -1 && getBalanceFactor(node.rightHealthNode) <= 0)
            return rotateLeft(node);
        if (balance < -1 && getBalanceFactor(node.rightHealthNode) > 0) {
            node.rightHealthNode = rotateRight(node.rightHealthNode);
            return rotateLeft(node);
        }

        return node;
    }

    public HealthNode findMinHealthNode(HealthNode node) {
        while (node.leftHealthNode != null)
            node = node.leftHealthNode;
        return node;
    }

    private HealthNode deleteMinHealthNode(HealthNode node) {
        if (node.leftHealthNode == null)
            return node.rightHealthNode;

        node.leftHealthNode = deleteMinHealthNode(node.leftHealthNode);
        updateHeight(node);

        int balance = getBalanceFactor(node);
        if (balance < -1 && getBalanceFactor(node.rightHealthNode) <= 0)
            return rotateLeft(node);
        if (balance < -1 && getBalanceFactor(node.rightHealthNode) > 0) {
            node.rightHealthNode = rotateRight(node.rightHealthNode);
            return rotateLeft(node);
        }

        return node;
    }

    // --- Ağaç Boş mu ---
    public boolean isEmpty() {
        return rootHealthNode == null;
    }

    // --- HealthKey >= verilen değer olan en küçük node (lower bound) ---
    public HealthNode findSufficientAndMinHealthNode(HealthNode node, int key) {
        HealthNode result = null;
        while (node != null) {
            if (node.healthKey >= key) {
                result = node;
                node = node.leftHealthNode;
            } else {
                node = node.rightHealthNode;
            }
        }
        return result;
    }
    public int getMaxHealth() {
        if (rootHealthNode == null) return 0;
        HealthNode healthNode = rootHealthNode;
        while (healthNode.rightHealthNode != null) {
            healthNode= healthNode.rightHealthNode;
        }
        return healthNode.healthKey;
    }

    // Priority 3 için: Dayanamayan (H <= Astranger) kartlar arasında
// en yüksek attack'lı, eğer eşitse en düşük healthKey'li kartı bulur.
    public HealthNode findMaxAttackAndMinHealthNode(HealthNode node, int maxHealthLimit) {
        if (node == null) return null;

        HealthNode best = null;

        // DFS tarzı gezinme (iteratif olmasına gerek yok)
        if (node.healthKey <= maxHealthLimit) {
            best = node;
        }

        HealthNode leftCandidate = findMaxAttackAndMinHealthNode(node.leftHealthNode, maxHealthLimit);
        HealthNode rightCandidate = findMaxAttackAndMinHealthNode(node.rightHealthNode, maxHealthLimit);

        // en iyi node'u seç
        best = compareHealthNodes(best, leftCandidate);
        best = compareHealthNodes(best, rightCandidate);

        return best;
    }

    // İki health node’u karşılaştırarak en iyi olanı döndürür
    private HealthNode compareHealthNodes(HealthNode a, HealthNode b) {
        if (a == null) return b;
        if (b == null) return a;

        Card ca = a.cardList.peekFirst(); // FIFO
        Card cb = b.cardList.peekFirst();

        if (ca == null) return b;
        if (cb == null) return a;

        // Öncelik: attack büyük, eşitse health küçük
        if (cb.attackCurrentValue > ca.attackCurrentValue) return b;
        if (cb.attackCurrentValue < ca.attackCurrentValue) return a;

        // Attack eşitse health küçük olan tercih edilir
        if (b.healthKey < a.healthKey) return b;
        if (b.healthKey > a.healthKey) return a;

        // Hâlâ eşitse FIFO gereği ilk eklenen zaten peekFirst() olduğu için fark yaratmaz
        return a;
    }


    // --- Yazdırma (debug) ---
    public void printHealthTreeInOrder(HealthNode node) {
        if (node == null) return;
        printHealthTreeInOrder(node.leftHealthNode);
        System.out.println("    HealthKey: " + node.healthKey + " (CardCount: " + node.cardList.size() + ")");
        printHealthTreeInOrder(node.rightHealthNode);
    }
}