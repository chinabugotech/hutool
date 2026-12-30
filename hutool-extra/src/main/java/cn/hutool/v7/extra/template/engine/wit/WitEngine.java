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

package cn.hutool.v7.extra.template.engine.wit;

import cn.hutool.v7.core.io.file.FileUtil;
import cn.hutool.v7.core.lang.Assert;
import cn.hutool.v7.extra.template.Template;
import cn.hutool.v7.extra.template.TemplateConfig;
import cn.hutool.v7.extra.template.engine.TemplateEngine;
import cn.hutool.v7.extra.template.TemplateException;
import org.febit.wit.Script;
import org.febit.wit.Wit;
import org.febit.wit.exception.NoSuchSourceException;
import org.febit.wit.io.Loader;
import org.febit.wit.io.Loaders;
import org.febit.wit.io.Source;

import java.io.File;
import java.nio.charset.Charset;

/**
 * Wit(http://zqq90.github.io/webit-script/)模板引擎封装
 *
 * @author Looly
 */
public class WitEngine implements TemplateEngine {

	private Wit engine;

	// --------------------------------------------------------------------------------- Constructor start
	/**
	 * 默认构造
	 */
	public WitEngine() {
		// SPI方式加载时检查库是否引入
		Assert.notNull(Wit.class);
	}

	/**
	 * 构造
	 *
	 * @param config 模板配置
	 */
	public WitEngine(final TemplateConfig config) {
		init(config);
	}

	/**
	 * 构造
	 *
	 * @param engine {@link Wit}
	 */
	public WitEngine(final Wit engine) {
		init(engine);
	}
	// --------------------------------------------------------------------------------- Constructor end


	@Override
	public TemplateEngine init(final TemplateConfig config) {
		init(createEngine(config));
		return this;
	}

	/**
	 * 初始化引擎
	 * @param engine 引擎
	 */
	private void init(final Wit engine){
		this.engine = engine;
	}

	@Override
	public Template getTemplate(final String resource) {
		if(null == this.engine){
			init(TemplateConfig.DEFAULT);
		}
		try {
			final Script script = engine.script(resource);
			if (!script.source().exists()) {
				throw new TemplateException("No such template resource: {}", resource);
			}
			return WitTemplate.wrap(script);
		} catch (final NoSuchSourceException e) {
			throw new TemplateException(e);
		}
	}

	/**
	 * 获取原始引擎的钩子方法，用于自定义特殊属性，如插件等
	 *
	 * @return {@link Wit}
	 * @since 5.8.7
	 */
	@Override
	public Wit getRaw() {
		return this.engine;
	}

	/**
	 * 创建引擎
	 *
	 * @param config 模板配置
	 * @return {@link Wit}
	 */
	private static Wit createEngine(final TemplateConfig config) {
		final Charset charset = null == config ? null : config.getCharset();
		return Wit.builder()
				.charset(charset)
				.loader(createLoader(config))
				.build();
	}

	/**
	 * 根据模板配置创建资源加载器
	 *
	 * @param config 模板配置
	 * @return {@link Loader}
	 */
	private static Loader createLoader(final TemplateConfig config) {
		final Charset charset = null == config ? null : config.getCharset();
		final boolean cacheEnabled = null == config || config.isUseCache();
		final Source.BeginWith beginWith = Source.BeginWith.TEMPLATE;

		if (null == config) {
			return Loaders.classpath()
					.charset(charset)
					.beginWith(beginWith)
					.cacheEnabled(cacheEnabled)
					.build();
		}

		switch (config.getResourceMode()) {
			case STRING:
				return Loaders.string()
						.beginWith(beginWith)
						.cacheEnabled(cacheEnabled)
						.build();
			case FILE:
				return Loaders.fileSystem()
						.charset(charset)
						.beginWith(beginWith)
						.cacheEnabled(cacheEnabled)
						.root(config.getPath())
						.build();
			case WEB_ROOT:
				final File root = FileUtil.file(FileUtil.getWebRoot(), config.getPath());
				return Loaders.fileSystem()
						.charset(charset)
						.beginWith(beginWith)
						.cacheEnabled(cacheEnabled)
						.root(FileUtil.getAbsolutePath(root))
						.build();
			case CLASSPATH:
			default:
				return Loaders.classpath()
						.charset(charset)
						.beginWith(beginWith)
						.cacheEnabled(cacheEnabled)
						.root(config.getPath())
						.build();
		}
	}
}
