package bioshock.game;

// $SF: renamed from: af
public class IntObjectHashMap {
    // $SF: renamed from: pt
    private HashBucket[] buckets;

    // $SF: renamed from: aZ
    public Object get(int key) {
        HashBucket[] v0 = this.buckets;
        HashBucket v1 = v0[(key & Integer.MAX_VALUE) % v0.length];

        while (v1 != null) {
            if (v1.key == key) {
                return v1.value;
            }
            v1 = v1.next;
        }

        return null;
    }

    private IntObjectHashMap(boolean $unused) {
        throw new java.lang.Error();
    }
}
