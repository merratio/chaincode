package chaincode;

import com.owlike.genson.Genson;
import org.hyperledger.fabric.contract.Context;
import org.hyperledger.fabric.contract.ContractInterface;
import org.hyperledger.fabric.contract.annotation.Contact;
import org.hyperledger.fabric.contract.annotation.Contract;
import org.hyperledger.fabric.contract.annotation.Default;
import org.hyperledger.fabric.contract.annotation.Info;
import org.hyperledger.fabric.contract.annotation.License;
import org.hyperledger.fabric.contract.annotation.Transaction;
import org.hyperledger.fabric.shim.ChaincodeException;

@Contract(
        name = "integritycc",
        info = @Info(
                title = "Patient Integrity Chaincode",
                description = "Stores and verifies SHA-256 hashes of patient records",
                version = "1.0.0",
                license = @License(
                        name = "Apache 2.0 License",
                        url = "http://www.apache.org/licenses/LICENSE-2.0.html"),
                contact = @Contact(
                        email = "admin@example.com",
                        name = "Integrity Admin",
                        url = "https://example.com")))
@Default
public final class IntegrityChaincode implements ContractInterface {

    private final Genson genson = new Genson();

    private enum IntegrityError {
        HASH_NOT_FOUND,
        HASH_ALREADY_EXISTS,
        INVALID_INPUT
    }

    // ─── Store ─────────────────────────────────────────────────────────────────

    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public HashRecord storeHash(final Context ctx, final String id, final String hash) {
        if (id == null || id.isBlank()) {
            throw new ChaincodeException("Medical Record ID must not be empty",
                    IntegrityError.INVALID_INPUT.toString());
        }
        if (hash == null || hash.isBlank()) {
            throw new ChaincodeException("Hash must not be empty",
                    IntegrityError.INVALID_INPUT.toString());
        }
        if (hashExists(ctx, id)) {
            throw new ChaincodeException(
                    "Hash for medical record  " + id + " already exists. Use updateHash to modify it.",
                    IntegrityError.HASH_ALREADY_EXISTS.toString());
        }

        HashRecord record = new HashRecord(id, hash, ctx.getStub().getTxTimestamp().toString());
        ctx.getStub().putStringState(id, genson.serialize(record));
        return record;
    }

    // ─── Update ────────────────────────────────────────────────────────────────

    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public HashRecord updateHash(final Context ctx, final String id, final String hash) {
        if (id == null || id.isBlank()) {
            throw new ChaincodeException("medical record ID must not be empty",
                    IntegrityError.INVALID_INPUT.toString());
        }
        if (hash == null || hash.isBlank()) {
            throw new ChaincodeException("Hash must not be empty",
                    IntegrityError.INVALID_INPUT.toString());
        }
        if (!hashExists(ctx, id)) {
            throw new ChaincodeException(
                    "Hash for medical record " + id + " does not exist. Use storeHash to create it.",
                    IntegrityError.HASH_NOT_FOUND.toString());
        }

        HashRecord record = new HashRecord(id, hash, ctx.getStub().getTxTimestamp().toString());
        ctx.getStub().putStringState(id, genson.serialize(record));
        return record;
    }

    // ─── Get ───────────────────────────────────────────────────────────────────

    @Transaction(intent = Transaction.TYPE.EVALUATE)
    public String getHash(final Context ctx, final String id) {
        if (id == null || id.isBlank()) {
            throw new ChaincodeException("Medical record ID must not be empty",
                    IntegrityError.INVALID_INPUT.toString());
        }

        String json = ctx.getStub().getStringState(id);

        if (json == null || json.isEmpty()) {
            throw new ChaincodeException(
                    "Hash for medical record " + id + " does not exist.",
                    IntegrityError.HASH_NOT_FOUND.toString());
        }

        HashRecord record = genson.deserialize(json, HashRecord.class);
        return record.getHash();
    }

    // ─── Delete ────────────────────────────────────────────────────────────────

    @Transaction(intent = Transaction.TYPE.SUBMIT)
    public void deleteHash(final Context ctx, final String id) {
        if (id == null || id.isBlank()) {
            throw new ChaincodeException("Medical record ID must not be empty",
                    IntegrityError.INVALID_INPUT.toString());
        }
        if (!hashExists(ctx, id)) {
            throw new ChaincodeException(
                    "Hash for medical record " + id + " does not exist.",
                    IntegrityError.HASH_NOT_FOUND.toString());
        }

        ctx.getStub().delState(id);
    }

    // ─── Helper ────────────────────────────────────────────────────────────────

    private boolean hashExists(final Context ctx, final String id) {
        String json = ctx.getStub().getStringState(id);
        return json != null && !json.isEmpty();
    }
}

