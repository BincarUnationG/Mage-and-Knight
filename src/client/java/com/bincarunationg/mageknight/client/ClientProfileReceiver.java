package com.bincarunationg.mageknight.client;

import com.bincarunationg.mageknight.net.ProfileSnapshot;
import com.bincarunationg.mageknight.net.ProfileSync;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/**
 * 客户端网络接收器：把服务端发来的数值写进 {@link ClientProfileCache}。
 *
 * <p>注意事项：
 * <ol>
 *     <li>在<b>网络线程</b>上把整个包读成一个 {@link ProfileSnapshot}，再切回客户端线程写缓存</li>
 *     <li>字段顺序由 {@link ProfileSnapshot#read} 统一负责，这里不再重复字段表。</li>
 * </ol>
 */
public final class ClientProfileReceiver {
	private ClientProfileReceiver() {
	}

	public static void register() {
		ClientPlayNetworking.registerGlobalReceiver(ProfileSync.CHANNEL,
				(client,
				 handler,
				 buf,
				 responseSender) -> {
			ProfileSnapshot snapshot = ProfileSnapshot.read(buf);
			client.execute(() -> ClientProfileCache.update(snapshot));
		});
	}
}
