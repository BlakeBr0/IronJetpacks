package com.blakebr0.ironjetpacks.client.sound;

import com.blakebr0.ironjetpacks.init.ModSounds;
import com.blakebr0.ironjetpacks.util.JetpackUtils;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@OnlyIn(Dist.CLIENT)
public class JetpackSound extends AbstractTickableSoundInstance {
	private static final Map<UUID, JetpackSound> PLAYING_FOR = Collections.synchronizedMap(new HashMap<>());
	private final Player player;
	
	public JetpackSound(Player player) {
		super(ModSounds.JETPACK.get(), SoundSource.PLAYERS, player.getRandom());
		this.player = player;
		this.looping = true;
		PLAYING_FOR.put(player.getUUID(), this);
	}
	
	public static boolean playing(UUID player) {
		synchronized (PLAYING_FOR) {
			return PLAYING_FOR.containsKey(player) && PLAYING_FOR.get(player) != null && !PLAYING_FOR.get(player).isStopped();
		}
	}

	public static void stop(UUID player) {
		synchronized (PLAYING_FOR) {
			var sound = PLAYING_FOR.remove(player);
			if (sound != null) {
				sound.stop();
			}
		}
	}

	@Override
	public void tick() {
		var pos = this.player.position();

		this.x = (float) pos.x();
		this.y = (float) pos.y() - 10;
		this.z = (float) pos.z();
		
		if (this.player.isRemoved() || !JetpackUtils.isFlying(this.player)) {
			stop(this.player.getUUID());
		}
	}
}
