package com.nancy.service.impl;

import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.nancy.dto.TbGoodsDto;
import com.nancy.mapper.TbGoodsDescMapper;
import com.nancy.mapper.TbGoodsMapper;
import com.nancy.pojo.TbGoods;
import com.nancy.pojo.TbGoodsDesc;
import com.nancy.pojo.TbGoodsExample;
import com.nancy.service.IGoodsService;
import com.nancy.util.PageInfo;
import com.nancy.util.PageParam;
import com.nancy.vo.TbGoodsDescVo;
import com.nancy.vo.TbGoodsVo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GoodsServiceImpl implements IGoodsService {

    private static final Logger log = LoggerFactory.getLogger(GoodsServiceImpl.class);

    @Autowired
    private TbGoodsMapper tbGoodsMapper;

    @Autowired
    private TbGoodsDescMapper tbGoodsDescMapper;

    @Override
    public void addGoods(TbGoodsDto tbGoodsDto) {
        TbGoods tbGoods = new TbGoods();
        BeanUtils.copyProperties(tbGoodsDto, tbGoods);
        if (tbGoods.getAuditStatus() == null) {
            tbGoods.setAuditStatus("0");
        }
        tbGoodsMapper.insertSelective(tbGoods);
        TbGoodsDesc tbGoodsDesc = tbGoodsDto.getGoodsDescDto();
        if (tbGoodsDesc != null) {
            tbGoodsDesc.setGoodsId(tbGoods.getId());
            tbGoodsDescMapper.insertSelective(tbGoodsDesc);
        }
    }

    @Override
    public void updateGoods(TbGoodsDto tbGoodsDto) {
        TbGoods tbGoods = new TbGoods();
        BeanUtils.copyProperties(tbGoodsDto, tbGoods);
        tbGoodsMapper.updateByPrimaryKey(tbGoods);
    }

    @Override
    public TbGoodsVo queryById(Long id) {
        TbGoods tbGoods = tbGoodsMapper.selectByPrimaryKey(id);
        if (tbGoods == null) return null;
        TbGoodsVo tbGoodsVo = new TbGoodsVo();
        BeanUtils.copyProperties(tbGoods, tbGoodsVo);
        // 联表查询商品描述
        TbGoodsDesc tbGoodsDesc = tbGoodsDescMapper.selectByPrimaryKey(id);
        tbGoodsVo.setGoodsDesc(tbGoodsDesc);
        return tbGoodsVo;
    }

    @Override
    public TbGoodsDescVo goodsDesc(Long id) {
        TbGoodsDesc tbGoodsDesc = tbGoodsDescMapper.selectByPrimaryKey(id);
        TbGoodsDescVo tbGoodsDescVo = new TbGoodsDescVo();
        BeanUtils.copyProperties(tbGoodsDesc, tbGoodsDescVo);
        return tbGoodsDescVo;
    }

    @Override
    public PageInfo<TbGoods> queryPage(PageParam<TbGoods> pageParam) {
        Page<Object> page = PageHelper.startPage(pageParam.getCurrentPage(), pageParam.getPageSize());
        TbGoodsExample tbGoodsExample = new TbGoodsExample();
        TbGoodsExample.Criteria criteria = tbGoodsExample.createCriteria();
        TbGoods condition = pageParam.getCondition();
        if (condition != null) {
            if (StrUtil.isNotBlank(condition.getGoodsName())) {
                criteria.andGoodsNameLike("%" + condition.getGoodsName() + "%");
            }
            if (StrUtil.isNotBlank(condition.getAuditStatus())) {
                criteria.andAuditStatusEqualTo(condition.getAuditStatus());
            }
        }
        List<TbGoods> tbGoods = tbGoodsMapper.selectByExample(tbGoodsExample);
        PageInfo<TbGoods> pageInfo = new PageInfo<>();
        pageInfo.setTotal(page.getTotal());
        pageInfo.setRows(tbGoods);
        return pageInfo;
    }

    @Override
    public List<TbGoods> queryAll() {
        return tbGoodsMapper.selectByExample(null);
    }

    @Override
    public void deleteById(Long id) {
        tbGoodsMapper.deleteByPrimaryKey(id);
    }

    @Override
    public void batchDelete(List<Long> ids) {
        TbGoodsExample tbGoodsExample = new TbGoodsExample();
        tbGoodsExample.createCriteria().andIdIn(ids);
        tbGoodsMapper.deleteByExample(tbGoodsExample);
    }
}
