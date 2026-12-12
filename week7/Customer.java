// Модель по заданию: https://gist.github.com/volodink/dd6cb258690eb3681dbea7c363400fa7
public class Customer {
    private Long id;
    private String name;
    private Integer tier;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getTier() { return tier; }
    public void setTier(Integer tier) { this.tier = tier; }

    @Override public String toString() {
        return "Customer{" + "id=" + id + ", " + "name=" + name + ", " + "tier=" + tier + "}";
    }
}
