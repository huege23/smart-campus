Vue.component('product-list', {
    props: {
        // 商品列表数据
        products: {
            type: Array,
            required: true,
            default: () => []
        },
        // 列表标题
        title: {
            type: String,
            default: '商品列表'
        },
        // 是否显示发布者信息
        showPublisher: {
            type: Boolean,
            default: true
        }
    },
    data() {
        return {
            // 预览相关状态
            previewVisible: false,
            previewImages: [],
            currentItem: {},
            // 收藏相关状态
            isFollowing: false,
            loading: false,
            newComment: ''
        };
    },
    template: `
    <div class="product-list-container">
      <!-- 空状态 -->
      <div v-if="products.length === 0" class="empty-state">
        <el-empty description="暂无相关商品"></el-empty>
      </div>

      <!-- 商品列表 -->
      <el-row :gutter="30" v-else>
        <el-col :span="6" v-for="(item, index) in products" :key="index">
          <div class="card-wrapper">
            <el-card class="product-card" :body-style="{ padding: '0px' }">
              <!-- 图片区域 - 点击触发预览 -->
              <div class="card-image-container" @click="showImagePreview(item.images, item)">
               <img :src="item.images[0]" class="image" alt="商品图片">
                <!-- 多张图片时显示数量标记 -->
                <div v-if="item.images && item.images.length > 1" class="image-count">
                  <i class="el-icon-picture"></i> {{ item.images.length }}
                </div>
              </div>
              <div class="card-info">
                <h3 class="title">{{ item.title || '未命名商品' }}</h3>
                <p class="content">{{ item.content || '暂无商品介绍内容'}}</p>
                <div class="meta">
                  <time class="time">{{ item.time || '暂无时间' }}</time>
                  <span class="price">{{ item.price || '暂无价格' }}</span>
                </div>
                <div class="publisher" v-if="showPublisher">
                  <span class="publisher-info">
                    <img class="publisher-avatar" :src="item.head">
                    <span class="publisher-name">{{ item.name || '未知发布者' }}</span>
                  </span>
                  <span class="view-count">
                    <i :class="item.is_favorite === 1 ? 'el-icon-star-on' : 'el-icon-star-off'"
                       @click="toggleFavorite(item)"></i>
                    {{ item.view_count }}
                  </span>
                </div>
              </div>
            </el-card>
          </div>
        </el-col>
      </el-row>

      <!-- 商品详情对话框 -->
      <el-dialog
        :visible.sync="previewVisible"
        title="商品详情"
        :close-on-click-modal="false"
        width="70%"
        custom-class="detail-dialog">
        <div class="detail-container">
          <!-- 左侧图片区域 -->
          <div class="detail-left">
            <el-carousel
              height="600px"
              indicator-position="outside"
              arrow="always"
              ref="previewCarousel">
              <el-carousel-item v-for="(img, idx) in previewImages" :key="idx">
                <div class="preview-image-wrapper">
                  <img :src="img" class="preview-image" alt="商品图片">
                  <div class="image-index">
                    {{ idx + 1 }}/{{ previewImages.length }}
                  </div>
                </div>
              </el-carousel-item>
            </el-carousel>
          </div>

          <!-- 右侧信息区域 -->
          <div class="detail-right">
            <!-- 商品基本信息 -->
            <div class="product-info">
              <h2 class="product-title">{{ currentItem.title || '未命名商品' }}</h2>
              <div class="price-section">
                <span class="price">{{ currentItem.price || '暂无价格' }}</span>
              </div>
              <div class="product-meta">
                <span class="time">{{ currentItem.time || '暂无时间' }}</span>
              </div>
              <div class="product-content">
                {{ currentItem.content || '暂无商品描述' }}
              </div>
            </div>

            <!-- 发布者信息 -->
            <div class="seller-info" v-if="showPublisher">
              <div class="seller-header">
                <el-avatar :src="currentItem.head" :size="50"></el-avatar>
                <div class="seller-details">
                  <h3>{{ currentItem.name || '未知发布者' }}</h3>
                  <el-rate
                    v-model="sellerRating"
                    disabled
                    show-score
                    text-color="#ff9900"
                    score-template="{value}">
                  </el-rate>
                </div>
              </div>
              <el-button
                :type="isFollowing ? 'default' : 'danger'" round
                @click="toggleFollow" :loading="loading">
                {{ isFollowing ? '已关注' : '+关注' }}
              </el-button>
            </div>

            <!-- 评论区 -->
            <div class="comment-section">
              <h3>商品评论</h3>
              <div class="comment-list">
                <div v-for="(comment, index) in currentItem.comments" :key="index" class="comment-item">
                  <el-avatar :size="40" :src="comment.avatar||'../../images/profile.png'"></el-avatar>
                  <div class="comment-content">
                    <div class="comment-author">{{ comment.name }}</div>
                    <div class="comment-text">{{ comment.judge_content }}</div>
                    <div class="comment-time">{{ comment.judge_time }}</div>
                  </div>
                </div>
              </div>

              <!-- 发表评论 -->
              <div class="comment-form">
                <el-input
                  type="textarea"
                  :rows="3"
                  placeholder="请输入您的评论"
                  v-model="newComment">
                </el-input>
                <el-button
                  type="primary"
                  @click="submitComment"
                  style="margin-top: 10px;">
                  发表评论
                </el-button>
              </div>
            </div>
          </div>
        </div>
        <span slot="footer" class="dialog-footer">
          <el-button @click="previewVisible = false">关闭</el-button>
        </span>
      </el-dialog>
    </div>
  `,
    computed: {
        sellerRating() {
            return 4.5;
        }
    },
    methods: {
        // 检查关注状态
        checkFollow() {
            this.loading = true;
            axios.get('../../user/goodslist/isFollow', {
                params: {user_id: this.currentItem.user_id}
            }).then(res => {
                if (res.data.code === 1) {
                    this.isFollowing = res.data.data;
                } else {
                    this.$message.error('关注状态查询失败');
                }
            }).catch(error => {
                console.error('关注请求失败', error);
                this.$message.error('关注失败，请重试');
            }).finally(() => {
                this.loading = false;
            });
        },
        // 切换关注状态
        toggleFollow() {
            if (this.loading || !this.currentItem) return;
            this.loading = true;
            const url = this.isFollowing
                ? '../../user/goodslist/removeFollow'
                : '../../user/goodslist/addFollow';
            axios.get(url, {
                params: {user_id: this.currentItem.user_id}
            }).then(res => {
                if (res.data.code === 1) {
                    this.isFollowing = !this.isFollowing;
                    this.$message.success(res.data.msg);
                } else {
                    this.$message.info(res.data.msg);
                }
            }).catch(error => {
                console.error('操作失败:', error);
                this.$message.error('操作失败，请重试');
            }).finally(() => {
                this.loading = false;
            });
        },
        // 显示图片预览
        showImagePreview(images, item) {
            if (!images || images.length === 0) {
                this.$message.warning('没有可预览的图片');
                return;
            }
            this.currentItem = {...item};
            this.previewImages = Array.isArray(images) ? images : [images];
            this.previewVisible = true;
            this.checkFollow(); // 检查关注状态
            // 初始化轮播
            this.$nextTick(() => {
                if (this.$refs.previewCarousel) {
                    this.$refs.previewCarousel.setActiveItem(0);
                }
            });
        },
        // 提交评论
        submitComment() {
            if (!this.newComment.trim()) {
                this.$message.warning('请输入评论内容');
                return;
            }
            const params = {
                goodsId: this.currentItem.id,
                content: this.newComment.trim()
            };
            axios.get('../../user/goodslist/add', {params})
                .then(res => {
                    if (res.data.code === 1) {
                        // 刷新评论列表
                        this.currentItem.comments = this.currentItem.comments || [];
                        this.currentItem.comments.unshift({
                            avatar: this.currentItem.avatar || '../../images/profile.png',
                            name: this.currentItem.name,
                            judge_content: this.newComment.trim(),
                            judge_time: new Date().toLocaleString()
                        });
                        this.$message.success(res.data.msg);
                        this.newComment = '';
                    } else {
                        this.$message.error(res.data.msg || '评论发表失败');
                    }
                }).catch(error => {
                console.error('评论提交失败', error);
                this.$message.error('网络错误，请重试');
            });
        },
        // 切换收藏状态
        toggleFavorite(item) {
            const newStatus = item.is_favorite === 1 ? 0 : 1;
            // 乐观更新UI
            item.is_favorite = newStatus;
            item.view_count = newStatus === 1
                ? (item.view_count || 0) + 1
                : Math.max(0, (item.view_count || 0) - 1);
            // 调用接口
            axios.get('../../user/goodslist/favorite', {
                params: {
                    goods_id: item.id,
                    status: newStatus,
                    user_id: item.user_id
                }
            }).then(res => {
                if (res.data.code !== 1) {
                    this.$message.error(res.data.msg || '操作失败');
                    this.rollbackUI(item, newStatus); // 回滚
                } else {
                    this.$message.success(newStatus === 1 ? '收藏成功' : '取消收藏成功');
                }
            }).catch(error => {
                console.error('请求失败:', error);
                this.$message.error('网络错误，请重试');
                this.rollbackUI(item, newStatus); // 回滚
            });
        },
        // 回滚UI状态
        rollbackUI(item, newStatus) {
            item.is_favorite = newStatus === 1 ? 0 : 1;
            item.view_count = newStatus === 1
                ? Math.max(0, (item.view_count || 0) - 1)
                : (item.view_count || 0) + 1;
        }
    }
});
