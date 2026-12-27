package com.github.lunatrius.ingameinfo.tag;

import com.github.lunatrius.ingameinfo.client.gui.overlay.InfoIcon;
import com.github.lunatrius.ingameinfo.handler.ConfigurationHandler;
import com.github.lunatrius.ingameinfo.tag.registry.TagRegistry;
import com.github.lunatrius.ingameinfo.util.StringConvertUtils;

import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.entity.player.EntityPlayer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public abstract class TagNearbyPlayer extends Tag {
	public static final int MAXIMUM_INDEX = 16;

	private static final Comparator<EntityPlayer> PLAYER_DISTANCE_COMPARATOR = (EntityPlayer playerA,
			EntityPlayer playerB) -> {
		if (Tag.player == null)
			return 0;

		final double distanceA = Tag.player.getDistanceSq(playerA);
		final double distanceB = Tag.player.getDistanceSq(playerB);
		if (distanceA > distanceB)
			return 1;
		else if (distanceA < distanceB)
			return -1;

		return 0;
	};
	protected static EntityPlayer[] nearbyPlayers = null;
	protected final int index;

	public TagNearbyPlayer(final int index) {
		this.index = index;
	}

	@Override
	public String getName() {
		if (this.index == -1)
			return super.getName();
		return super.getName() + this.index;
	}

	@Override
	public String[] getAliases() {
		final String[] aliases = super.getAliases();
		final String[] aliasesIndexed = new String[aliases.length];
		for (int i = 0; i < aliases.length; i++)
			aliasesIndexed[i] = aliases[i] + this.index;
		return aliasesIndexed;
	}

	@Override
	public boolean isIndexed() {
		return this.index == -1 ? false : true;
	}

	@Override
	public int getMaximumIndex() {
		return MAXIMUM_INDEX - 1;
	}

	@Override
	public String getCategory() {
		return "nearbyplayer";
	}

	protected static void updateNearbyPlayers() {
		if (nearbyPlayers == null) {
			final List<EntityPlayer> playerList = new ArrayList<EntityPlayer>();
			for (final EntityPlayer player : world.playerEntities) {
				if (player == Tag.player)
					continue;
				if (!player.isInvisible() || ConfigurationHandler.displayInvisiblePlayer)
					playerList.add(player);
			}

			Collections.sort(playerList, PLAYER_DISTANCE_COMPARATOR);
			nearbyPlayers = playerList.toArray(new EntityPlayer[playerList.size()]);
		}
	}

	public static class Name extends TagNearbyPlayer {
		public Name(final int index) {
			super(index);
		}

		@Override
		public String getValue() {
			updateNearbyPlayers();
			if (nearbyPlayers.length > this.index)
				return nearbyPlayers[this.index].getDisplayName().getFormattedText();
			return "";
		}
	}

	public static class Distance extends TagNearbyPlayer {
		public Distance(final int index) {
			super(index);
		}

		@Override
		public String getValue() {
			updateNearbyPlayers();
			if (nearbyPlayers.length > this.index)
				return String.format(Locale.ENGLISH, "%.2f", nearbyPlayers[this.index].getDistance(player));
			return "-1";
		}
	}

	public static class Icon extends TagNearbyPlayer {
		public Icon(final int index) {
			super(index);
		}

		@Override
		public String getValue() {
			updateNearbyPlayers();
			if (nearbyPlayers.length > this.index) {
				final NetHandlerPlayClient connection = minecraft.getConnection();
				if (connection == null)
					return "";

				final NetworkPlayerInfo playerInfo = connection.getPlayerInfo(nearbyPlayers[this.index].getUniqueID());
				final InfoIcon icon = new InfoIcon(playerInfo.getLocationSkin());
				icon.setTextureData(8, 8, 8, 8, 64, 64);
				icon.setDisplayDimensions(0, 0, 8, 8);
				info.add(icon);
				return getIconTag(icon);
			}
			return "";
		}
	}

	public static class Health extends TagNearbyPlayer {
		public Health(int index) {
			super(index);
		}

		@Override
		public String getValue() {
			updateNearbyPlayers();
			if (nearbyPlayers.length > this.index) {
				float playerHealth = nearbyPlayers[this.index].getHealth();
				return StringConvertUtils.getFloatDisplayFormat(playerHealth, ConfigurationHandler.healthDecimalPlace);
			}
			return "-1";
		}
	}

	public static class MaxHealth extends TagNearbyPlayer {
		public MaxHealth(int index) {
			super(index);
		}

		@Override
		public String getValue() {
			updateNearbyPlayers();
			if (nearbyPlayers.length > this.index) {
				float playerHealth = nearbyPlayers[this.index].getMaxHealth();
				return StringConvertUtils.getFloatDisplayFormat(playerHealth, ConfigurationHandler.healthDecimalPlace);
			}
			return "-1";
		}
	}
	
	public static class Absorption extends TagNearbyPlayer {
		public Absorption(int index) {
			super(index);
		}

		@Override
		public String getValue() {
			updateNearbyPlayers();
			if (nearbyPlayers.length > this.index) {
				float playerAbsorption = nearbyPlayers[this.index].getAbsorptionAmount();
				return StringConvertUtils.getFloatDisplayFormat(playerAbsorption, ConfigurationHandler.healthDecimalPlace);
			}
			return "-1";
		}
	}
	
	public static class Ping extends TagNearbyPlayer {
		public Ping(int index) {
			super(index);
		}

		@Override
		public String getValue() {
			updateNearbyPlayers();
			int ping = -1;
			if (nearbyPlayers.length > this.index) {
				try {
					final NetworkPlayerInfo playerInfo = minecraft.getConnection()
						.getPlayerInfo(nearbyPlayers[this.index].getUniqueID());
					ping = playerInfo.getResponseTime();
				} catch (final Exception e) {
				}
			}
			return String.valueOf(ping);
		}
	}

	public static void register() {
		for (int i = 0; i < MAXIMUM_INDEX; i++) {
			TagRegistry.INSTANCE.register(new Name(i).setName("nearbyplayername"));
			TagRegistry.INSTANCE.register(new Distance(i).setName("nearbyplayerdistance"));
			TagRegistry.INSTANCE.register(new Icon(i).setName("nearbyplayericon"));
			TagRegistry.INSTANCE.register(new Health(i).setName("nearbyplayerhealth"));
			TagRegistry.INSTANCE.register(new MaxHealth(i).setName("nearbyplayermaxhealth"));
			TagRegistry.INSTANCE.register(new Absorption(i).setName("nearbyplayerabsorption"));
		}
	}

	public static void releaseResources() {
		nearbyPlayers = null;
	}
}
