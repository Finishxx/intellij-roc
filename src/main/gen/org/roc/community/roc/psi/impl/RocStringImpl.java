// This is a generated file. Not intended for manual editing.
package org.roc.community.roc.psi.impl;

import java.util.List;
import org.jetbrains.annotations.*;
import com.intellij.lang.ASTNode;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiElementVisitor;
import com.intellij.psi.util.PsiTreeUtil;
import static org.roc.community.roc.psi.RocTypes.*;
import org.roc.community.roc.psi.*;

public class RocStringImpl extends RocExprImpl implements RocString {

  public RocStringImpl(@NotNull ASTNode node) {
    super(node);
  }

  @Override
  public void accept(@NotNull RocVisitor visitor) {
    visitor.visitString(this);
  }

  @Override
  public void accept(@NotNull PsiElementVisitor visitor) {
    if (visitor instanceof RocVisitor) accept((RocVisitor)visitor);
    else super.accept(visitor);
  }

  @Override
  @Nullable
  public RocLiteralTypeSuffix getLiteralTypeSuffix() {
    return findChildByClass(RocLiteralTypeSuffix.class);
  }

  @Override
  @NotNull
  public List<RocStringInterpolation> getStringInterpolationList() {
    return PsiTreeUtil.getChildrenOfTypeAsList(this, RocStringInterpolation.class);
  }

  @Override
  @NotNull
  public PsiElement getStringEnd() {
    return findNotNullChildByType(STRING_END);
  }

  @Override
  @NotNull
  public PsiElement getStringStart() {
    return findNotNullChildByType(STRING_START);
  }

}
