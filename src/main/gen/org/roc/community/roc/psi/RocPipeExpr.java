// This is a generated file. Not intended for manual editing.
package org.roc.community.roc.psi;

import java.util.List;
import org.jetbrains.annotations.*;
import com.intellij.psi.PsiElement;

public interface RocPipeExpr extends RocExpr {

  @NotNull
  List<RocExpr> getExprList();

  @NotNull
  RocExpr getLeft();

  @Nullable
  RocExpr getRight();

}
