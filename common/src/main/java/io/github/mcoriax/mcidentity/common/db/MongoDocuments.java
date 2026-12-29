package io.github.mcoriax.mcidentity.common.db;

import com.mongodb.client.model.Filters;
import io.github.mcoriax.mcidentity.api.model.PlayerStats;
import io.github.mcoriax.mcidentity.common.model.PlayerStatsRecord;
import org.bson.Document;
import org.bson.conversions.Bson;

import java.util.Date;
import java.util.UUID;

/**
 * The document layout of the {@link MongoDB} backend: collection and field
 * names, and the mapping between documents and the player model.
 *
 * <p><strong>Internal.</strong> Package-private. Kept apart from the backend
 * so the backend reads as the {@code IMCIdentityDB} operations alone. The
 * collections mirror the SQL tables of the same names.</p>
 */
final class MongoDocuments {

    static final String COLLECTION_STATS = "player_stats";

    static final String FIELD_ID = "_id";

    static final String FIELD_PLAYER_UUID = "player_uuid";

    static final String FIELD_STAT_POINTS = "stat_points";

    private MongoDocuments() {
    }

    static Bson byPlayer(UUID playerUuid) {
        return Filters.eq(FIELD_ID, playerUuid.toString());
    }

    static Document toStatsDocument(PlayerStats stats) {
        return new Document(FIELD_STAT_POINTS, stats.getStatPoints())
            .append("energy", stats.getEnergy())
            .append("health", stats.getHealth())
            .append("food", stats.getFood())
            .append("strength", stats.getStrength())
            .append("defense", stats.getDefense())
            .append("wisdom", stats.getWisdom())
            .append("luck", stats.getLuck())
            .append("agility", stats.getAgility())
            .append("resilience", stats.getResilience());
    }

    static PlayerStats readStats(Document doc) {
        return new PlayerStatsRecord(doc.getInteger(FIELD_STAT_POINTS, 0),
            doc.getInteger("energy", 0), doc.getInteger("health", 0), doc.getInteger("food", 20),
            doc.getInteger("strength", 0), doc.getInteger("defense", 0), doc.getInteger("wisdom", 0),
            doc.getInteger("luck", 0), doc.getInteger("agility", 0), doc.getInteger("resilience", 0));
    }

}
