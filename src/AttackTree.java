public class AttackTree {

    public AttackNode rootAttackNode;

    public static class SelectedCard {
        public Card card = null;
        public int priority = 0;

        public SelectedCard(Card card,int priority){
            this.card = card;
            this.priority = priority;
        }

        public Card getCard() {
            return card;
        }

        public void setCard(Card card) {
            this.card = card;
        }

        public int getPriority() {
            return priority;
        }

        public void setPriority(int priority) {
            this.priority = priority;
        }
    }

    private int getHeight(AttackNode n) {
        if (n == null) {
            return (0);
        }
        return n.height;
    }

    private void updateHeight(AttackNode n) {
        if (n != null) {
            int lHeight = getHeight(n.leftAttackNode);
            int rHeight = getHeight(n.rightAttackNode);
            n.height = 1 + Math.max(lHeight, rHeight);
        }
    }


    //avş yapmak için iki dal arasındaki yükseklik farkını döndürüyor.
    private int getBalanceFactor(AttackNode n) {
        if (n == null)
            return 0;
        return getHeight(n.leftAttackNode) - getHeight(n.rightAttackNode);
    }

    private void recomputeMaxHealth(AttackNode n) {
        if (n == null) {
            return;
        }

        int leftMax = 0;
        int rightMax = 0;
        int selfMax = 0;

        if (n.leftAttackNode != null) {
            leftMax = n.leftAttackNode.maxHealth;
        }

        if (n.rightAttackNode != null) {
            rightMax = n.rightAttackNode.maxHealth;
        }

        if (n.healthTree != null) {
            selfMax = n.healthTree.getMaxHealth();
        }

        n.maxHealth = selfMax;
        if (leftMax > n.maxHealth) {
            n.maxHealth = leftMax;
        }
        if (rightMax > n.maxHealth) {
            n.maxHealth = rightMax;
        }
    }


    private AttackNode rotateRight(AttackNode y) {
        AttackNode x  = y.leftAttackNode;
        AttackNode T2 = (x != null) ? x.rightAttackNode : null;

        x.rightAttackNode = y;
        y.leftAttackNode  = T2;

        updateHeight(y);
        updateHeight(x);
        recomputeMaxHealth(y);
        recomputeMaxHealth(x);
        return x;
    }

    private AttackNode rotateLeft(AttackNode x) {
        AttackNode y  = x.rightAttackNode;
        AttackNode T2 = (y != null) ? y.leftAttackNode : null;

        y.leftAttackNode = x;
        x.rightAttackNode = T2;

        updateHeight(x);
        updateHeight(y);
        recomputeMaxHealth(x);
        recomputeMaxHealth(y);
        return y;
    }

    private AttackNode balanceNode(AttackNode node) {
        if (node == null) return null;

        int balance = getBalanceFactor(node);

        if (balance > 1 && getBalanceFactor(node.leftAttackNode) >= 0)
            return rotateRight(node);

        if (balance > 1 && getBalanceFactor(node.leftAttackNode) < 0) {
            node.leftAttackNode = rotateLeft(node.leftAttackNode);
            return rotateRight(node);
        }

        if (balance < -1 && getBalanceFactor(node.rightAttackNode) <= 0)
            return rotateLeft(node);

        if (balance < -1 && getBalanceFactor(node.rightAttackNode) > 0) {
            node.rightAttackNode = rotateRight(node.rightAttackNode);
            return rotateLeft(node);
        }

        return node;
    }

    // > key olan EN KÜÇÜK attack node (in-order successor anchor)
    public AttackNode successorAttack(int key) {
        AttackNode curr = rootAttackNode, succ = null;
        while (curr != null) {
            if (key < curr.attackKey) {   // daha büyük attack
                succ = curr;              // aday
                curr = curr.leftAttackNode;
            } else {
                curr = curr.rightAttackNode;
            }
        }
        return succ;
    }

    public AttackNode insertAttackNode(AttackNode node, int attackKey, Card card) {
        if (node == null) {
            AttackNode nn = new AttackNode(attackKey);
            // ilk kartı healthTree’ye ekle
            nn.healthTree.insertHealthNode(card);
            nn.height = 1;
            nn.maxHealth = card.healthCurrentValue;
            return nn;
        }

        if (attackKey < node.attackKey) {
            node.leftAttackNode = insertAttackNode(node.leftAttackNode, attackKey, card);
        } else if (attackKey > node.attackKey) {
            node.rightAttackNode = insertAttackNode(node.rightAttackNode, attackKey, card);
        } else {
            // aynı attackKey → bu node’un HealthTree’sine ekle (FIFO korunur)
            node.healthTree.insertHealthNode(card);
        }

        // meta + dengeleme
        updateHeight(node);
        recomputeMaxHealth(node);
        return balanceNode(node);
    }

    public AttackNode removeAttackNode(AttackNode node, int attackKey, Card card) {
        if (node == null) return null;

        if (attackKey < node.attackKey) {
            node.leftAttackNode = removeAttackNode(node.leftAttackNode, attackKey, card);
        } else if (attackKey > node.attackKey) {
            node.rightAttackNode = removeAttackNode(node.rightAttackNode, attackKey, card);
        } else {
            // bu node: yalnızca verilen kartı kendi healthTree’sinden kaldır
            node.healthTree.removeHealthNode(card);

            // eğer bu attackKey altında hiç kart kalmadıysa node’u kaldır
            if (node.healthTree.isEmpty()) {
                if (node.leftAttackNode == null)  return node.rightAttackNode;
                if (node.rightAttackNode == null) return node.leftAttackNode;

                // 2 çocuk → successor ile değiştir
                AttackNode succ = findMinAttackNode(node.rightAttackNode);
                node.attackKey  = succ.attackKey;
                node.healthTree = succ.healthTree;
                node.rightAttackNode = deleteMinAttackNode(node.rightAttackNode);
            }
        }

        // meta + dengeleme
        updateHeight(node);
        recomputeMaxHealth(node);
        return balanceNode(node);
    }

    private AttackNode findMinAttackNode(AttackNode n) {
        while (n.leftAttackNode != null) n = n.leftAttackNode;
        return n;
    }

    private AttackNode deleteMinAttackNode(AttackNode n) {
        if (n.leftAttackNode == null) return n.rightAttackNode;
        n.leftAttackNode = deleteMinAttackNode(n.leftAttackNode);
        updateHeight(n);
        recomputeMaxHealth(n);
        return balanceNode(n);
    }

    // ===================================
    // ======= Seçim yardımcıları =========
    // ===================================
    // >= key olan ilk attack node (lower bound)
    public AttackNode lowerBoundAttack(int key) {
        AttackNode curr = rootAttackNode, ans = null;
        while (curr != null) {
            if (curr.attackKey >= key) { ans = curr; curr = curr.leftAttackNode; }
            else curr = curr.rightAttackNode;
        }
        return ans;
    }

    // < key olan EN BÜYÜK attack node (predecessor anchor)
    public AttackNode predecessorAttack(int key) {
        AttackNode curr = rootAttackNode, pred = null;
        while (curr != null) {
            if (curr.attackKey < key) { pred = curr; curr = curr.rightAttackNode; }
            else curr = curr.leftAttackNode;
        }
        return pred;
    }

    // Verilen node’un in-order predecessor’ı
    private AttackNode predecessorOf(AttackNode node) {
        if (node == null) return null;
        return predecessorAttack(node.attackKey);
    }

    // En büyük attack node (sağ uç)
    private AttackNode maximumAttackNode() {
        AttackNode n = rootAttackNode;
        if (n == null) return null;
        while (n.rightAttackNode != null) n = n.rightAttackNode;
        return n;
    }

    // HealthTree içinden: en küçük health node (parametreli)
    private HealthNode minHealthNode(HealthNode node) {
        if (node == null) return null;
        while (node.leftHealthNode != null) node = node.leftHealthNode;
        return node;
    }

    // ===================================
    // ======= Priority tarayıcıları =====
    // ===================================

    // P1: Acur >= Hstr && Hcur > Astr  → minimal Acur (lower_bound + sırayla dene)
    // P1: Acur >= Hstr && Hcur > Astr  → minimal Acur (lower_bound + sırayla dene)
    private SelectedCard tryPriority1(int Astr, int Hstr) {
        AttackNode node = lowerBoundAttack(Hstr); // Acur ≥ Hstr, en küçükten başla
        while (node != null) {
            if (node.maxHealth > Astr) { // bu alt ağaçta yaşayabilen var
                HealthNode h = node.healthTree.findSufficientAndMinHealthNode(
                        node.healthTree.rootHealthNode, Astr + 1); // min H ≥ Astr+1
                if (h != null && !h.cardList.isEmpty()) {
                    Card c = h.cardList.peekFirst(); // FIFO (tie-break), priority 1 değişmez
                    return new SelectedCard(c, 1);
                }
            }
            node = successorAttack(node.attackKey); // daha büyük Acur (hala minimal arıyoruz)
        }
        return null;
    }




    // P2: Acur < Hstr && Hcur > Astr → maksimal Acur (predecessor zinciri)
    private SelectedCard tryPriority2(int Astr, int Hstr) {
        AttackNode node = predecessorAttack(Hstr); // Acur < Hstr, en büyükten başla
        while (node != null) {
            if (node.maxHealth > Astr) { // bu alt ağaçta yaşayabilen var
                HealthNode h = node.healthTree.findSufficientAndMinHealthNode(
                        node.healthTree.rootHealthNode, Astr + 1); // min H ≥ Astr+1
                if (h != null && !h.cardList.isEmpty()) {
                    Card c = h.cardList.peekFirst(); // FIFO, priority 2 kalır
                    return new SelectedCard(c, 2);
                }
            }
            // daha küçük Acur tarafına in (hala maksimumu arıyoruz)
            node = predecessorAttack(node.attackKey);
        }
        return null;
    }



    private SelectedCard tryPriority3(int Astr, int Hstr) {
        AttackNode node = lowerBoundAttack(Hstr); // Acur ≥ Hstr, en küçükten başla
        while (node != null) {
            // Bu attack node’da ölecek bir kart var mı? (min H ≤ Astr)
            HealthNode hmin = minHealthNode(node.healthTree.rootHealthNode);
            if (hmin != null && !hmin.cardList.isEmpty() && hmin.healthKey <= Astr) {
                Card c = hmin.cardList.peekFirst(); // min Hcur düğümünden FIFO
                return new SelectedCard(c, 3);
            }
            node = successorAttack(node.attackKey); // sıradaki daha büyük Acur (min Acur şartı için)
        }
        return null;
    }

    // AttackTree.java içine

    // Sağdan (en büyük attack) başlayıp ilk uygun P4 adayı döndürür
    private SelectedCard tryPriority4(int strangerAttack, int strangerHealth) {
        AttackNode node = rootAttackNode;
        AttackNode bestAttackNode = null;

        // 1) En büyük attack'lı DOLU düğümü bul (sağa doğru olabildiğince git)
        while (node != null) {
            if (node.healthTree != null && !node.healthTree.isEmpty()) {
                // Bu düğüm dolu. Sağda daha büyük varsa önce onu dene.
                if (node.rightAttackNode != null) {
                    node = node.rightAttackNode;
                } else {
                    bestAttackNode = node;
                    break;
                }
            } else {
                // Boşsa daha büyük olabilecek sağa git
                node = node.rightAttackNode;
            }
        }

        // Sağ uç boşsa, genel sağdan-sola tarama yap (AVL rotasyonları sonrası güvenli tarama)
        if (bestAttackNode == null) {
            bestAttackNode = findRightmostNonEmpty(rootAttackNode);
            if (bestAttackNode == null) return null;
        }

        // 2) Sağdan sola; her düğüm için min health node'u kontrol et
        AttackNode cursor = bestAttackNode;
        while (cursor != null) {
            if (cursor.healthTree != null && !cursor.healthTree.isEmpty()) {
                // Bu attack için en küçük H_cur
                HealthNode hmin = cursor.healthTree.findMinHealthNode(cursor.healthTree.rootHealthNode);
                if (hmin != null && !hmin.cardList.isEmpty()) {
                    // FIFO: listenin başı en önce girendir
                    Card candidate = hmin.cardList.peekFirst();

                    // P4 koşulları: öldürmez ve yaşamaz
                    int Acur = candidate.attackCurrentValue;
                    int Hcur = candidate.healthCurrentValue;

                    boolean doesNotKill = (Acur < strangerHealth);            // "öldürmez"
                    boolean doesNotSurvive = (Hcur - strangerAttack) <= 0;    // "yaşamaz"

                    if (doesNotKill && doesNotSurvive) {
                        return new SelectedCard(candidate, 4);
                    }
                }
            }
            // Bu attack seviyesinde uygun yoksa, bir küçük attack'a in
            cursor = findPredecessorAttackNode(cursor.attackKey);
        }

        // Hiç uygun P4 yoksa null
        return null;
    }

    // Sağdan en dolu düğüm (yoksa null)
    private AttackNode findRightmostNonEmpty(AttackNode node) {
        AttackNode res = null;
        AttackNode cur = node;
        while (cur != null) {
            if (cur.healthTree != null && !cur.healthTree.isEmpty()) {
                res = cur;                   // en sağdaki dolu node'u akılda tut
                cur = cur.rightAttackNode;   // daha sağ var mı bak
            } else {
                // boşsa daha sağda dolu olabilir
                cur = cur.rightAttackNode;
            }
        }
        return res;
    }

    // In-order predecessor (attackKey olarak kendinden küçük en büyük)
    private AttackNode findPredecessorAttackNode(int key) {
        AttackNode cur = rootAttackNode;
        AttackNode pred = null;
        while (cur != null) {
            if (key <= cur.attackKey) {
                cur = cur.leftAttackNode;
            } else {
                pred = cur;
                cur = cur.rightAttackNode;
            }
        }
        return pred;
    }

// HealthTree içinde minimum health düğümü (yoksa null)
// (HealthTree'de zaten var ama güvenlik için burada da basit sarmalayıcı)

    // ===================================
    // ========== KAMU API ================
    // ===================================

    public SelectedCard findBestCard(int strangerAttack, int strangerHealth) {
        SelectedCard s;

        s = tryPriority1(strangerAttack, strangerHealth);
        if (s != null) return s;

        s = tryPriority2(strangerAttack, strangerHealth);
        if (s != null) return s;

        s = tryPriority3(strangerAttack, strangerHealth);
        if (s != null) return s;

        s = tryPriority4(strangerAttack,strangerHealth);
        if (s != null) return s;

        return new SelectedCard(null, 0);
    }


    // İsteğe bağlı: toplam kart sayısı (debug/istatistik)
    public int deckCount() { return deckCountRec(rootAttackNode); }
    private int deckCountRec(AttackNode node) {
        if (node == null) return 0;
        int left  = deckCountRec(node.leftAttackNode);
        int right = deckCountRec(node.rightAttackNode);
        return left + right + countHealthTree(node.healthTree.rootHealthNode);
    }
    private int countHealthTree(HealthNode n) {
        if (n == null) return 0;
        return countHealthTree(n.leftHealthNode) + n.cardList.size() + countHealthTree(n.rightHealthNode);
    }

    // AttackTree.java içine ekle

    // Tüm ağaç: her AttackNode altındaki tüm HealthNode'ları "attack , health : [queue]" formatında döker
    public String dumpQueues() {
        return dumpAttackRec(rootAttackNode);
    }

    private String dumpAttackRec(AttackNode an) {
        if (an == null) return "";
        String res = "";
        res += dumpAttackRec(an.leftAttackNode);
        res += dumpHealthRec(an.healthTree.rootHealthNode, an.attackKey);
        res += dumpAttackRec(an.rightAttackNode);
        return res;
    }

    private String dumpHealthRec(HealthNode hn, int attackKey) {
        if (hn == null) return "";
        String res = "";
        res += dumpHealthRec(hn.leftHealthNode, attackKey);

        // tek satır: "attack , health : [name1,name2,...]\n"
        String line = attackKey + " , " + hn.healthKey + " : [";
        boolean first = true;
        MyFIFOList.Node currentNode = hn.cardList.getHeadNode();
        while (currentNode != null) {
            Card c = currentNode.card; // Kartı node'dan al

            if (!first) line += ",";
            line += c.cardName;     // Senin kodunla aynı
            first = false;

            currentNode = currentNode.next; // Bir sonraki node'a geç
        }
        line += "]\n";
        res += line;

        res += dumpHealthRec(hn.rightHealthNode, attackKey);
        return res;
    }

}
