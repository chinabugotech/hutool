package cn.hutool.poi.excel.sax;

/**
 * 单元格数据类型枚举
 * 
 * @author Looly
 *
 */
public enum CellDataType {
	/** Boolean类型 */
	BOOL("b"),
	/** 类型错误 */
	ERROR("e"),
	/** 计算结果类型，此类型使用f标签辅助判断，而非属性 */
	FORMULA("formula"),
	/** 富文本类型 */
	INLINESTR("inlineStr"),
	/** 共享字符串索引类型 */
	SSTINDEX("s"),
	/** 数字类型，此类型为默认类型，t属性可省略，POI等工具会显式写为t="n" */
	NUMBER("n"),
	/** 日期类型，此类型使用值判断，而非属性 */
	DATE("m/d/yy"),
	/** 空类型 */
	NULL("");

	/** 属性值 */
	private final String name;

	/**
	 * 构造
	 * 
	 * @param name 类型属性值
	 */
	CellDataType(String name) {
		this.name = name;
	}

	/**
	 * 获取对应类型的属性值
	 * 
	 * @return 属性值
	 */
	public String getName() {
		return name;
	}

	/**
	 * 类型字符串转为枚举
	 * @param name 类型字符串
	 * @return 类型枚举
	 */
	public static CellDataType of(String name) {
		if(null == name) {
			//默认数字
			return NUMBER;
		}
		
		if(BOOL.name.equals(name)) {
			return BOOL;
		}else if(ERROR.name.equals(name)) {
			return ERROR;
		}else if(INLINESTR.name.equals(name)) {
			return INLINESTR;
		}else if(SSTINDEX.name.equals(name)) {
			return SSTINDEX;
		}else if(FORMULA.name.equals(name)) {
			return FORMULA;
		}else if(NUMBER.name.equals(name)) {
			return NUMBER;
		}else {
			return NULL;
		}
	}
}
