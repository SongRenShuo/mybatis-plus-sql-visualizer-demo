package cn.song.jpademo.core;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.JoinType;
import javax.persistence.criteria.Path;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import javax.transaction.Transactional;
import java.lang.reflect.InvocationTargetException;
import java.text.ParseException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static org.apache.commons.lang3.StringUtils.substringBefore;
import static org.apache.commons.lang3.reflect.MethodUtils.invokeMethod;
import static org.springframework.util.StringUtils.split;

public abstract class CoreCurdService<T extends EntityTemplate, R extends CoreRepository<T>> {

    @Autowired
    private R repository;

    private static final String ID = "id_eq";
    public static final String FATCH_ROLE_PER = "fatchRoleRer";
    public static final String MANY_TO_MANY_SPLIT = "MM";


    @Transactional
    public Page<T> findAllByParams(QueryForm form, List<String> fatch) {
        Specification<T> specification = getSpec(form, fatch);
        Pageable pageable = getPage(form);
        return repository.findAll(specification, pageable);
    }

    /**
     *
     */
    public Page<T> findAllByParams(QueryForm form) {
        return findAllByParams(form, null);
    }

    public List<T> findAllByParams() {
        QueryForm form = new QueryForm();
        form.setParams(new HashMap<>());
        Specification<T> specification = getSpec(form, null);
        return repository.findAll(specification);
    }

    public List<T> findAllByParams(Map<String,Object> map) {
        QueryForm form = new QueryForm();
        form.setParams(map);
        Specification<T> specification = getSpec(form, null);
        return repository.findAll(specification);
    }

    private Specification<T> getSpec(QueryForm form, List<String> fatch) {
        return initSpecification(form, fatch);
    }


    public T findOneByParams(Map<String, Object> map) {
        return findOneByParams(map, null);
    }

    @Transactional
    public T findOneByParams(Map<String, Object> map, List<String> fatch) {
        QueryForm form = new QueryForm();
        form.setParams(map);
        Specification<T> specification = initSpecification(form, fatch);
        List<T> l = repository.findAll(specification);
        if (l != null && l.size() > 0) {
            return l.get(0);
        }
        return null;
    }

    public T findById(String id) {
        return findById(id, null);
    }

    public T findById(String id, List<String> fatch) {
        Map<String, Object> map = new HashMap<String, Object>();
        map.put(ID, id);
        return findOneByParams(map, fatch);
    }

    private Specification initSpecification(QueryForm form, List<String> fatch) {
        return new Specification<T>() {

            /**
             * 构造断言
             * @param root 实体对象引用
             * @param query 规则查询对象
             * @param cb 规则构建对象
             * @return 断言
             */
            @Override
            public Predicate toPredicate(Root<T> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
                List<Predicate> predicates = null;
                try {
                    predicates = initParams(form, root, query, cb);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return cb.and(predicates.toArray(new Predicate[0]));
            }

            private List<Predicate> initParams(QueryForm form, Root<T> root, CriteriaQuery<?> query, CriteriaBuilder cb) throws Exception {
                List<Predicate> ps = new ArrayList<Predicate>();
                for (String key : form.getParams().keySet()) {
                    String name = substringBefore((String) key, "_");
                    String operator = key.toString().substring(key.toString().lastIndexOf("_") + 1);
                    Object val = form.getParams().get(key);
                    Predicate predicate = initPredicate(cb, root, name, operator, val, fatch);
                    if (predicate != null) {
                        ps.add(predicate);
                    }

                }
                return ps;
            }

            private Predicate initPredicate(CriteriaBuilder builder, Root<T> root,
                                            String name, String operator, Object val, List<String> fatch)
                    throws ParseException, NoSuchMethodException, IllegalAccessException, InvocationTargetException {

                if (fatch != null && fatch.size() > 0) {

                    for (String fa : fatch) {
                        //TODO
//                        多层级联暂时没找到好方法，临时这么写下
                        if (Objects.equals(FATCH_ROLE_PER, fa)) {
                            root.fetch("user", JoinType.INNER);
                            root.fetch("roles", JoinType.INNER).fetch("pres", JoinType.INNER);
                            continue;
                        }
                        root.fetch(fa, JoinType.INNER);

                    }
                }

                if (val == null) {
                    return null;
                }
                if (val instanceof String) {
                    if (StringUtils.isEmpty((String) val)) {
                        return null;
                    }
                }
                String[] names = split(name, "-");
                Path path = null;
                try {
                    path = root.get(names[0]);
                } catch (Exception e) {
                    return null;
                }

                if (names.length == 2) {
                    if (names[1].startsWith(MANY_TO_MANY_SPLIT)) {
                        path = root.joinSet(names[0], JoinType.LEFT).get(names[1].replaceAll(MANY_TO_MANY_SPLIT, ""));
                    } else {
                        path = path.get(names[1]);
                    }
                }


                if ("eq".equals(operator)) {
                    return builder.equal(path, val);
                } else if ("isNull".equals(operator)) {
                    return builder.isNull(path);
                } else if ("isNotNull".equals(operator)) {
                    return builder.isNotNull(path);
                } else if ("like".equals(operator)) {
                    return builder.like(path, "%" + val + "%");
                } else if ("likeR".equals(operator)) {
                    return builder.like(path, val + "%");
                } else if ("likeL".equals(operator)) {
                    return builder.like(path, "%" + val);
                } else if ("gt".equals(operator)) {
                    return builder.greaterThan(path, (Comparable) val);
                } else if ("lt".equals(operator)) {
                    return builder.lessThan(path, (Comparable) val);
                } else if ("ge".equals(operator)) {
                    return builder.greaterThanOrEqualTo(path, (Comparable) val);
                } else if ("le".equals(operator)) {
                    return builder.lessThanOrEqualTo(path, (Comparable) val);
                } else if ("gtFormatDate".equals(operator)) {
                    return builder.greaterThan(path, DateUtil.parse(val.toString(), "yyyy-MM-dd"));
                } else if ("ltFormatDate".equals(operator)) {
                    return builder.lessThan(path, DateUtil.parse(val.toString(), "yyyy-MM-dd"));
                } else if ("geFormatDate".equals(operator)) {
                    return builder.greaterThanOrEqualTo(path, DateUtil.parse(val.toString(), "yyyy-MM-dd"));
                } else if ("leFormatDate".equals(operator)) {
                    return builder.lessThanOrEqualTo(path, DateUtil.parse(val.toString(), "yyyy-MM-dd"));
                } else if ("gtFormatDateTime".equals(operator)) {
                    return builder.greaterThan(path, DateUtil.parse(val.toString(), "yyyy-MM-dd HH:mm:ss"));
                } else if ("ltFormatDateTime".equals(operator)) {
                    return builder.lessThan(path, DateUtil.parse(val.toString(), "yyyy-MM-dd HH:mm:ss"));
                } else if ("geFormatDateTime".equals(operator)) {
                    return builder.greaterThanOrEqualTo(path, DateUtil.parse(val.toString(), "yyyy-MM-dd HH:mm:ss"));
                } else if ("leFormatDateTime".equals(operator)) {
                    return builder.lessThanOrEqualTo(path, DateUtil.parse(val.toString(), "yyyy-MM-dd HH:mm:ss"));
                } else if ("sgt".equals(operator)) {
                    return builder.greaterThan(path, (Comparable) val);
                } else if ("slt".equals(operator)) {
                    return builder.lessThan(path, (Comparable) val);
                } else if ("sge".equals(operator)) {
                    return builder.greaterThanOrEqualTo(path, (Comparable) val);
                } else if ("sle".equals(operator)) {
                    return builder.lessThanOrEqualTo(path, (Comparable) val);
                } else if ("dgt".equals(operator)) {
                    val = val + " 00:00:00";
                    return builder.greaterThan(path, DateUtil.parse(val.toString(), "yyyy-MM-dd HH:mm:ss"));
                } else if ("dlt".equals(operator)) {
                    val = val + " 23:59:59";
                    return builder.lessThan(path, DateUtil.parse(val.toString(), "yyyy-MM-dd HH:mm:ss"));
                } else if ("dge".equals(operator)) {
                    val = val + " 00:00:00";
                    return builder.greaterThanOrEqualTo(path, DateUtil.parse(val.toString(), "yyyy-MM-dd HH:mm:ss"));
                } else if ("dle".equals(operator)) {
                    val = val + " 23:59:59";
                    return builder.lessThanOrEqualTo(path, DateUtil.parse(val.toString(), "yyyy-MM-dd HH:mm:ss"));
                } else if ("in".equals(operator)) {
                    CriteriaBuilder.In<Object> in = builder.in(path);
                    String[] vs = split((String) val, ",");
                    for (int i = 0; i < vs.length; i++) {
                        in.value(vs[i]);
                    }

                    return in;
                } else if ("notIn".equals(operator)) {
                    CriteriaBuilder.In<Object> in = builder.in(path);
                    String[] vs = split((String) val, ",");
                    for (int i = 0; i < vs.length; i++) {
                        in.value(vs[i]);
                    }

                    return builder.not(in);
                } else if ("inInteger".equals(operator)) {
                    CriteriaBuilder.In<Object> in = builder.in(path);
                    String[] vs = split(Convert.toStr(val), ",");
                    for (int i = 0; i < vs.length; i++) {
                        in.value(Integer.valueOf(vs[i]));
                    }

                    return in;
                } else if ("ne".equals(operator)) {
                    return builder.notEqual(path, val);
                }

                if (StrUtil.startWith(operator, "is")) {
                    return (Predicate) invokeMethod(builder, operator, path);
                }

                if (StrUtil.startWith(operator, "ignore")) {
                    return null;
                }

                return (Predicate) invokeMethod(builder, operator, path, val);
            }
        };
    }

    private Pageable getPage(QueryForm form) {
        Sort sort = Sort.by(Sort.Direction.DESC, "createTime");
        return PageRequest.of(form.getPageNum() - 1, form.getPageSize(), sort);
    }


    /**
     * 保存或更新实体信息。注意：如果需要获取实体的id，需要用实体接收在获取
     * @param entity 实体
     */
    public T saveOrUpdate(T entity) {
        entity.setCreateTime(LocalDateTime.now());
        return repository.save(entity);
    }
}
