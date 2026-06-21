package com.nancy.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.nancy.dto.TbGoodsDto;
import com.nancy.dto.TbSellerDto;
import com.nancy.dto.TbSellerUpdatePwdDto;
import com.nancy.mapper.TbGoodsDescMapper;
import com.nancy.mapper.TbGoodsMapper;
import com.nancy.mapper.TbSellerMapper;
import com.nancy.pojo.*;
import com.nancy.service.ISellerService;
import com.nancy.util.PageInfo;
import com.nancy.util.PageParam;
import com.nancy.util.PasswordUtil;
import com.nancy.vo.TbGoodsDescVo;
import com.nancy.vo.TbSellerVo;
import org.apache.shiro.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SellerServiceImpl implements ISellerService {
    private static final Logger log = LoggerFactory.getLogger(SellerServiceImpl.class);

    @Autowired
    private TbSellerMapper tbSellerMapper;

    @Autowired
    private TbGoodsMapper tbGoodsMapper;

    @Autowired
    private TbGoodsDescMapper tbGoodsDescMapper;

    @Override
    public TbSeller queryBySellerId(String sellerId) {
        TbSeller tbSeller = tbSellerMapper.selectByPrimaryKey(sellerId);
        return tbSeller;
    }

    @Override
    public TbSeller getSellerInfo() {
        //获取当前登录用户id
        Object principal = SecurityUtils.getSubject().getPrincipal();
        TbSeller tbSellerInfo = queryBySellerId((String) principal);
        return tbSellerInfo;
    }

    @Override
    public PageInfo<TbSellerVo> querySellerPage(PageParam<TbSellerDto> pageParam) {
        //使用pageHelper开启分页功能，传入当前页码和每页显示条数
        Page<Object> page = PageHelper.startPage(pageParam.getCurrentPage(), pageParam.getPageSize());
        //创建商家查询条件对象
        TbSellerExample tbSellerExample = new TbSellerExample();
        //创建查询条件构建器
        TbSellerExample.Criteria criteria = tbSellerExample.createCriteria();
        //动态添加查询条件
        //如果商家名称不为空，添加名称模糊查询
        if (StrUtil.isNotBlank(pageParam.getCondition().getName())){
            criteria.andNameLike("%" + pageParam.getCondition().getName() + "%");
        }
        //如果商家状态不为空，添加商家状态查询
        if (StrUtil.isNotBlank(pageParam.getCondition().getStatus())){
            criteria.andStatusEqualTo(pageParam.getCondition().getStatus());
        }
        //执行查询
        List<TbSeller> tbSellers = tbSellerMapper.selectByExample(tbSellerExample);
        //初始化分页结果对象，并从page对象中获取总记录数
        PageInfo<TbSellerVo> pageInfo = new PageInfo<>();
        pageInfo.setTotal(page.getTotal());
        //遍历tbSellers,逐个转换为tbSellerVo
        List<TbSellerVo> tbSellerVos = new ArrayList<>();
        for(TbSeller tbSeller : tbSellers){
            //创建tbSellerVo对象，用于转换接收
            TbSellerVo tbSellerVo = new TbSellerVo();
            BeanUtils.copyProperties(tbSeller,tbSellerVo);
            tbSellerVos.add(tbSellerVo);
        }

        //将转换后的tbSellerVo对象设置到分页对象的condition中并返回
        pageInfo.setRows(tbSellerVos);
        return pageInfo;
    }

    @Override
    public void sellerRegister(TbSellerDto tbSellerDto) {
        //将dto转成pojo
        TbSeller tbSeller = new TbSeller();
        BeanUtils.copyProperties(tbSellerDto,tbSeller);
        //默认状态：未审核
        tbSeller.setStatus("0");
        // 生成新密码(使用工具类)
        String salt = "f8fbb9f2";
        String encryptedNewPassword = PasswordUtil.encryptPassword(tbSeller.getPassword(),salt);
        tbSeller.setPassword(encryptedNewPassword);
        tbSeller.setSalt(salt);
        tbSellerMapper.insertSelective(tbSeller);
    }

    @Override
    public void updateSeller(TbSellerDto tbSellerDto) {
        //将dto转为pojo
        TbSeller tbSeller = new TbSeller();
        BeanUtils.copyProperties(tbSellerDto,tbSeller);
        // 根据 sellerId（主键）更新非空字段
        tbSellerMapper.updateByPrimaryKeySelective(tbSeller);
    }

    //修改商家密码
    @Override
    public void updateSellerPassword(TbSellerUpdatePwdDto tbSellerUpdatePwdDto) {
        // 1. 获取当前登录用户ID
        Object principal = SecurityUtils.getSubject().getPrincipal();
        String sellerId = (String) principal;

        // 2. 从数据库查询当前商家信息
        TbSeller tbSeller = tbSellerMapper.selectByPrimaryKey(sellerId);
        if (tbSeller == null) {
            throw new RuntimeException("用户不存在");
        }

        // 3. 验证旧密码(使用工具类)
        String oldPassword = tbSellerUpdatePwdDto.getPass();
        String encryptedOldPassword = PasswordUtil.encryptPassword(oldPassword, tbSeller.getSalt());

        if (!encryptedOldPassword.equals(tbSeller.getPassword())) {
            throw new RuntimeException("旧密码错误");
        }

        // 4. 验证新密码
        String newPass = tbSellerUpdatePwdDto.getNewPass();
        String rePass = tbSellerUpdatePwdDto.getRePass();
        if (newPass == null || !newPass.equals(rePass)) {
            throw new RuntimeException("两次输入的新密码不一致");
        }

        // 5. 生成新密码(使用工具类)
        String encryptedNewPassword = PasswordUtil.encryptPassword(newPass, tbSeller.getSalt());

        // 6. 更新数据库
        TbSeller updateSeller = new TbSeller();
        updateSeller.setSellerId(sellerId);
        updateSeller.setPassword(encryptedNewPassword);
        tbSellerMapper.updateByPrimaryKeySelective(updateSeller);
    }

    @Override
    public void updateGoods(TbGoodsDto tbGoodsDto) {
        //将dto转为pojo
        TbGoods tbGoods = new TbGoods();
        BeanUtils.copyProperties(tbGoodsDto,tbGoods);
        tbGoodsMapper.updateByPrimaryKey(tbGoods);
    }

    @Override
    public void addGoods(TbGoodsDto tbGoodsDto) {
        TbGoods tbGoods = new TbGoods();
        BeanUtils.copyProperties(tbGoodsDto,tbGoods);
        // 新增商品默认审核状态为"未申请"
        if (tbGoods.getAuditStatus() == null) {
            tbGoods.setAuditStatus("0");
        }
        tbGoodsMapper.insertSelective(tbGoods);
        // 插入商品描述（前端传的 goodsDescDto）
        TbGoodsDesc tbGoodsDesc = tbGoodsDto.getGoodsDescDto();
        if (tbGoodsDesc != null) {
            tbGoodsDesc.setGoodsId(tbGoods.getId());
            tbGoodsDescMapper.insertSelective(tbGoodsDesc);
        }
    }

    @Override
    public TbGoodsDescVo goodsDesc(Long id) {
        TbGoodsDesc tbGoodsDesc = tbGoodsDescMapper.selectByPrimaryKey(id);
        TbGoodsDescVo tbGoodsDescVo = new TbGoodsDescVo();
        BeanUtils.copyProperties(tbGoodsDesc,tbGoodsDescVo);
        return tbGoodsDescVo;
    }

    @Override
    public PageInfo<TbGoods> queryPage(PageParam<TbGoods> pageParam) {
        log.info("=== 分页查询开始 ===");
        log.info("PageParam 完整内容: {}", pageParam);

        //开启分页查询
        Page<Object> page = PageHelper.startPage(pageParam.getCurrentPage(), pageParam.getPageSize());
        //创建查询条件
        TbGoodsExample tbGoodsExample = new TbGoodsExample();
        TbGoodsExample.Criteria criteria = tbGoodsExample.createCriteria();
        //动态添加条件
        TbGoods condition = pageParam.getCondition();
        if (condition != null) {
            if (StrUtil.isNotBlank(condition.getGoodsName())) {
                criteria.andGoodsNameLike("%" + condition.getGoodsName() + "%");
                log.info("已添加 LIKE: goodsName LIKE '%{}%'", condition.getGoodsName());
            }
            if (StrUtil.isNotBlank(condition.getAuditStatus())) {
                criteria.andAuditStatusEqualTo(condition.getAuditStatus());
                log.info("已添加等值: auditStatus = {}", condition.getAuditStatus());
            }
        }
        log.info("criteria valid: {}",
            !tbGoodsExample.getOredCriteria().isEmpty()
            && tbGoodsExample.getOredCriteria().get(0).isValid());

        //执行查询
        List<TbGoods> tbGoods = tbGoodsMapper.selectByExample(tbGoodsExample);
        log.info("查询结果条数: {}", tbGoods.size());

        PageInfo<TbGoods> pageInfo = new PageInfo<>();
        pageInfo.setTotal(page.getTotal());
        pageInfo.setRows(tbGoods);
        return pageInfo;
    }

    @Override
    public List<TbGoods> queryAll() {
        List<TbGoods> tbGoods = tbGoodsMapper.selectByExample(null);
        return tbGoods;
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
