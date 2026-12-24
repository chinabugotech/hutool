/*
 * Copyright (c) 2013-2026 Hutool Team.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.hutool.v7.json.engine.jackson;

import com.fasterxml.jackson.databind.module.SimpleModule;

import java.io.Serial;

/**
 * Hutool兼容的Jackson模块，主要兼容：
 * <ul>
 *   <li>时间戳和日期格式的兼容</li>
 *   <li>Hutool的JSON序列化</li>
 * </ul>
 *
 * @author Looly
 * @since 7.0.0
 */
public class HutoolModule extends SimpleModule {
	@Serial
	private static final long serialVersionUID = 1L;

	/**
	 * 构造
	 *
	 * @param dateFormat 日期格式，null表示使用时间戳
	 */
	public HutoolModule(final String dateFormat) {
		super();
		this.addSerializer(new JacksonTemporalSerializer(dateFormat));
		this.addSerializer(new HutoolJSONSerializer());
	}
}
