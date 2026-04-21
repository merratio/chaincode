package chaincode;

import com.owlike.genson.annotation.JsonProperty;
import org.hyperledger.fabric.contract.annotation.DataType;
import org.hyperledger.fabric.contract.annotation.Property;

import java.util.Objects;

@DataType()
public final class HashRecord {

    @Property()
    private final String id;

    @Property()
    private final String hash;

    @Property()
    private final String lastUpdated;

    public HashRecord(
            @JsonProperty("id") final String id,
            @JsonProperty("hash") final String hash,
            @JsonProperty("lastUpdated") final String lastUpdated) {
        this.id = id;
        this.hash = hash;
        this.lastUpdated = lastUpdated;
    }

    public String getId() {
        return id;
    }

    public String getHash() {
        return hash;
    }

    public String getLastUpdated() {
        return lastUpdated;
    }

    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        HashRecord other = (HashRecord) obj;
        return Objects.equals(id, other.id)
                && Objects.equals(hash, other.hash)
                && Objects.equals(lastUpdated, other.lastUpdated);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, hash, lastUpdated);
    }

    @Override
    public String toString() {
        return this.getClass().getSimpleName()
                + " [id=" + id
                + ", hash=" + hash
                + ", lastUpdated=" + lastUpdated + "]";
    }
}
